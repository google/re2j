/*
 * Copyright (c) 2020 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
package com.google.re2j;

import com.google.common.collect.Sets;
import com.google.common.collect.SortedSetMultimap;
import com.google.common.collect.TreeMultimap;
import com.google.googlejavaformat.java.Formatter;
import com.google.googlejavaformat.java.FormatterException;
import com.ibm.icu.impl.UPropertyAliases;
import com.ibm.icu.lang.UCharacter;
import com.ibm.icu.lang.UCharacterCategory;
import com.ibm.icu.lang.UProperty;
import com.ibm.icu.lang.UScript;
import com.squareup.javapoet.FieldSpec;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeName;
import com.squareup.javapoet.TypeSpec;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import javax.lang.model.element.Modifier;

/**
 * Generates Unicode data tables for RE2J. The output of this program should be written to {@code
 * UnicodeTables.java}. Code is google-java-formatted before being emitted.
 *
 * <p>Tables are delta- and VLQ-encoded into a single printable-ASCII {@link String} using a 90-char
 * alphabet (ASCII [32, 126] excluding {@code "}, {@code '}, {@code <}, {@code >}, and {@code \}).
 * Excluding quotes and backslash avoids escaping in Java, JavaScript, and Objective-C literals, and
 * excluding {@code <}/{@code >} avoids accidental HTML {@code </script>} closing tags when embedded
 * inline (J2ObjC separately splits C/Objective-C trigraph sequences such as {@code ??!} during code
 * generation). Printable ASCII stays 1 byte/char in JVM {@code CONSTANT_Utf8}, J2CL, and J2ObjC,
 * and fits well below the 65,535-byte JVM {@code CONSTANT_Utf8} string-literal limit. The 7
 * single-letter container categories ({@code C}, {@code L}, {@code M}, {@code N}, {@code P}, {@code
 * S}, {@code Z}) are omitted and computed lazily by merging their leaf subcategories on demand.
 */
public class UnicodeTablesGenerator {
  private static final int VLQ_ASCII_START = 32;
  private static final int VLQ_ASCII_END = 126;
  // Must remain sorted ascending; shared by buildVlqAlphabet() and emitted Vlq.decodeDigit().
  private static final char[] VLQ_EXCLUDED = {'"', '\'', '<', '>', '\\'};
  private static final int VLQ_BASE =
      (VLQ_ASCII_END - VLQ_ASCII_START + 1 - VLQ_EXCLUDED.length) / 2;
  private static final String VLQ_ALPHABET = buildVlqAlphabet();
  private static final int STRING_CHUNK_SIZE = 90;
  private static final int MAX_JVM_STRING_LITERAL_BYTES = 65_535;

  private static final TypeName RANGE_MAP_TYPE =
      ParameterizedTypeName.get(ConcurrentMap.class, String.class, int[].class);

  private final TypeSpec.Builder unicodeTables =
      TypeSpec.classBuilder("UnicodeTables").addModifiers(Modifier.FINAL);

  private final SortedMap<Integer, Integer> sortedOrbits = generateCaseFoldOrbits();

  public static void main(String[] args) {
    new UnicodeTablesGenerator();
  }

  public UnicodeTablesGenerator() {
    SortedMap<String, SortedSet<String>> containers = new TreeMap<>();
    Map<Integer, CodepointRange> ranges = new HashMap<>();
    Map<Integer, CodepointRange> scriptRanges = new HashMap<>();
    SortedSetMultimap<Integer, Integer> scriptMap = TreeMultimap.create();
    SortedSetMultimap<Integer, Integer> categoryMap = TreeMultimap.create();

    for (int i = 0; i < UCharacter.MAX_CODE_POINT; i++) {
      if (!UCharacter.isValidCodePoint(i)) {
        continue;
      }

      int type = UCharacter.getType(i);
      if (type == UCharacterCategory.UNASSIGNED) {
        continue;
      }

      String shortName = getShortName(type);
      if (shortName == null) {
        throw new IllegalStateException(
            "missing short name for " + UCharacterCategory.toString(type));
      }
      if (shortName.length() != 2) {
        throw new IllegalStateException("Expected 2-letter category short name: " + shortName);
      }
      containers.computeIfAbsent(shortName.substring(0, 1), k -> new TreeSet<>()).add(shortName);

      int script = UScript.getScript(i);
      scriptMap.put(script, i);
      ranges.computeIfAbsent(type, key -> new CodepointRange(shortName)).add(i);
      scriptRanges.computeIfAbsent(script, key -> new CodepointRange(UScript.getName(key))).add(i);
      categoryMap.put(type, i);
    }

    SortedMap<String, CodepointRange> sortedCategories = sortRanges(ranges.values());
    SortedMap<String, CodepointRange> sortedScripts = sortRanges(scriptRanges.values());
    SortedMap<String, CodepointRange> sortedFoldScripts = new TreeMap<>();
    for (Integer script : scriptMap.keySet()) {
      String name = UScript.getName(script);
      CodepointRange r = computeFoldExceptions(name, scriptMap.get(script));
      if (r != null) {
        sortedFoldScripts.put(name, r);
      }
    }
    SortedMap<String, CodepointRange> sortedFoldCategories = new TreeMap<>();
    for (Integer category : categoryMap.keySet()) {
      String name = getShortName(category);
      CodepointRange r = computeFoldExceptions(name, categoryMap.get(category));
      if (r != null) {
        sortedFoldCategories.put(name, r);
      }
    }

    StringBuilder data = new StringBuilder();
    String categoryIndex = packGroup(data, sortedCategories);
    String scriptIndex = packGroup(data, sortedScripts);
    String foldCategoryIndex = packGroup(data, sortedFoldCategories);
    String foldScriptIndex = packGroup(data, sortedFoldScripts);
    String foldRangesData = encodeFoldRanges(sortedOrbits);

    addCacheField("categories");
    addCacheField("scripts");
    addCacheField("foldScript");
    addCacheField("foldCategories");

    addStringConstant("CATEGORY_INDEX", categoryIndex);
    addStringConstant("SCRIPT_INDEX", scriptIndex);
    addStringConstant("FOLD_CATEGORY_INDEX", foldCategoryIndex);
    addStringConstant("FOLD_SCRIPT_INDEX", foldScriptIndex);
    addStringConstant("DATA", data.toString());

    unicodeTables.addType(buildVlqHelperClass());
    unicodeTables.addType(
        buildCaseOrbitClass(sortedOrbits.firstKey(), sortedOrbits.lastKey(), foldRangesData));

    addLookupEntryPoint("category", "categories", "CATEGORY_INDEX", true);
    addLookupEntryPoint("script", "scripts", "SCRIPT_INDEX", false);
    addLookupEntryPoint("foldScript", "foldScript", "FOLD_SCRIPT_INDEX", false);
    addLookupEntryPoint("foldCategory", "foldCategories", "FOLD_CATEGORY_INDEX", false);

    unicodeTables.addMethod(buildLookupMethod());
    unicodeTables.addMethod(buildFindOffsetMethod());
    unicodeTables.addMethod(buildMakeContainerMethod(containers));
    unicodeTables.addMethod(buildMergeMethod());
    unicodeTables.addMethod(buildAppendTripleMethod());
    unicodeTables.addMethod(MethodSpec.constructorBuilder().addModifiers(Modifier.PRIVATE).build());

    JavaFile javaFile =
        JavaFile.builder("com.google.re2j", unicodeTables.build())
            .skipJavaLangImports(true)
            .addFileComment(
                "Generated at $L by Java $L using Unicode version $L.\n",
                Instant.now(),
                System.getProperty("java.version"),
                UCharacter.getUnicodeVersion())
            .addFileComment(
                "Do not change this file, your edits will be lost. Instead change $L.java.",
                UnicodeTablesGenerator.class.getSimpleName())
            .build();

    String source = javaFile.toString();
    try {
      source = new Formatter().formatSource(source);
    } catch (FormatterException e) {
      System.err.println("google-java-format reported an error, the output is most likely invalid");
      e.printStackTrace();
    }

    System.out.print(source);
  }

  private static SortedMap<String, CodepointRange> sortRanges(Collection<CodepointRange> input) {
    SortedMap<String, CodepointRange> sorted = new TreeMap<>();
    for (CodepointRange r : input) {
      r.finish();
      sorted.put(r.getName(), r);
    }
    return sorted;
  }

  private void addCacheField(String name) {
    unicodeTables.addField(
        FieldSpec.builder(RANGE_MAP_TYPE, name, Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
            .initializer("new $T<>()", ConcurrentHashMap.class)
            .build());
  }

  private void addStringConstant(String name, String value) {
    if (value.length() > MAX_JVM_STRING_LITERAL_BYTES) {
      throw new IllegalStateException(
          name + " length " + value.length() + " exceeds JVM CONSTANT_Utf8 limit");
    }
    unicodeTables.addField(
        FieldSpec.builder(String.class, name, Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
            .initializer("$L", chunkedStringLiteral(value))
            .build());
  }

  private void addLookupEntryPoint(
      String methodName, String cacheField, String indexField, boolean allowContainer) {
    unicodeTables.addMethod(
        MethodSpec.methodBuilder(methodName)
            .addModifiers(Modifier.STATIC)
            .returns(int[].class)
            .addParameter(String.class, "name")
            .addStatement("return lookup($L, $L, name, $L)", cacheField, indexField, allowContainer)
            .build());
  }

  // Self-contained nested class so referencing FOLD_RANGES does not initialize UnicodeTables.
  private static TypeSpec buildCaseOrbitClass(int minFold, int maxFold, String foldRangesData) {
    return TypeSpec.classBuilder("CaseOrbit")
        .addModifiers(Modifier.STATIC, Modifier.FINAL)
        .addField(
            FieldSpec.builder(int.class, "MIN_FOLD", Modifier.STATIC, Modifier.FINAL)
                .initializer("0x$L", String.format("%04X", minFold))
                .build())
        .addField(
            FieldSpec.builder(int.class, "MAX_FOLD", Modifier.STATIC, Modifier.FINAL)
                .initializer("0x$L", String.format("%04X", maxFold))
                .build())
        .addField(
            FieldSpec.builder(
                    String.class, "DATA", Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
                .initializer("$L", chunkedStringLiteral(foldRangesData))
                .build())
        .addField(
            FieldSpec.builder(int[].class, "FOLD_RANGES", Modifier.STATIC, Modifier.FINAL)
                .initializer("Vlq.decodeFoldRanges(DATA)")
                .build())
        .addMethod(MethodSpec.constructorBuilder().addModifiers(Modifier.PRIVATE).build())
        .build();
  }

  // Stateless helper so CaseOrbit and UnicodeTables do not trigger each other's initialization.
  private static TypeSpec buildVlqHelperClass() {
    TypeSpec.Builder vlq =
        TypeSpec.classBuilder("Vlq")
            .addJavadoc(
                "Stateless little-endian base-$L VLQ decoder over printable ASCII [{@code $L},"
                    + " {@code $L}] excluding quotes, angle brackets, and backslash. Digit values"
                    + " {@code [0, $L]} terminate the integer; {@code [$L, $L]} emit {@code d - $L}"
                    + " and continue.\n",
                VLQ_BASE,
                VLQ_ASCII_START,
                VLQ_ASCII_END,
                VLQ_BASE - 1,
                VLQ_BASE,
                VLQ_BASE * 2 - 1,
                VLQ_BASE)
            .addModifiers(Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL);

    MethodSpec.Builder decodeDigit =
        MethodSpec.methodBuilder("decodeDigit")
            .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
            .returns(int.class)
            .addParameter(char.class, "c")
            .addStatement("int d = c - $L", VLQ_ASCII_START);
    for (int i = VLQ_EXCLUDED.length - 1; i >= 0; i--) {
      char ch = VLQ_EXCLUDED[i];
      String literal = (ch == '\\' || ch == '\'') ? "\\" + ch : String.valueOf(ch);
      if (i == VLQ_EXCLUDED.length - 1) {
        decodeDigit.beginControlFlow("if (c > '$L')", literal);
      } else {
        decodeDigit.nextControlFlow("else if (c > '$L')", literal);
      }
      decodeDigit.addStatement("return d - $L", i + 1);
    }
    vlq.addMethod(decodeDigit.endControlFlow().addStatement("return d").build());

    vlq.addMethod(
        MethodSpec.methodBuilder("decodeVlq")
            .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
            .returns(int.class)
            .addParameter(String.class, "data")
            .addParameter(int[].class, "pos")
            .addStatement("int result = 0")
            .addStatement("int mult = 1")
            .addStatement("int i = pos[0]")
            .beginControlFlow("while (true)")
            .addStatement("int d = decodeDigit(data.charAt(i++))")
            .beginControlFlow("if (d < $L)", VLQ_BASE)
            .addStatement("pos[0] = i")
            .addStatement("return result + d * mult")
            .endControlFlow()
            .addStatement("result += (d - $L) * mult", VLQ_BASE)
            .addStatement("mult *= $L", VLQ_BASE)
            .endControlFlow()
            .build());

    vlq.addMethod(
        MethodSpec.methodBuilder("decodeRanges")
            .addJavadoc(
                "Decodes {@code count} delta-encoded {@code (lo, hi, stride)} triples starting at"
                    + " {@code offset}. Each triple stores {@code (gap << 1) | (stride != 1)},"
                    + " {@code (hi - lo) / stride}, and (when bit 0 is set) {@code stride - 2}.\n")
            .addModifiers(Modifier.STATIC)
            .returns(int[].class)
            .addParameter(String.class, "data")
            .addParameter(int.class, "offset")
            .addStatement("int[] pos = new int[] {offset}")
            .addStatement("int count = decodeVlq(data, pos)")
            .addStatement("int[] out = new int[count * 3]")
            .addStatement("int prev = -1")
            .beginControlFlow("for (int i = 0; i < count * 3; i += 3)")
            .addStatement("int tag = decodeVlq(data, pos)")
            .addStatement("int lo = prev + 1 + (tag >>> 1)")
            .addStatement("int span = decodeVlq(data, pos)")
            .addStatement("int stride = (tag & 1) == 0 ? 1 : decodeVlq(data, pos) + 2")
            .addStatement("int hi = lo + span * stride")
            .addStatement("out[i] = lo")
            .addStatement("out[i + 1] = hi")
            .addStatement("out[i + 2] = stride")
            .addStatement("prev = hi")
            .endControlFlow()
            .addStatement("return out")
            .build());

    vlq.addMethod(
        MethodSpec.methodBuilder("decodeFoldRanges")
            .addJavadoc(
                "Decodes {@code count} delta-encoded {@code (lo, hi, delta)} case-fold triples"
                    + " with zigzag-encoded signed {@code delta}.\n")
            .addModifiers(Modifier.STATIC)
            .returns(int[].class)
            .addParameter(String.class, "data")
            .addStatement("int[] pos = new int[] {0}")
            .addStatement("int count = decodeVlq(data, pos)")
            .addStatement("int[] out = new int[count * 3]")
            .addStatement("int prev = -1")
            .beginControlFlow("for (int i = 0; i < count * 3; i += 3)")
            .addStatement("int lo = prev + 1 + decodeVlq(data, pos)")
            .addStatement("int hi = lo + decodeVlq(data, pos)")
            .addStatement("int zz = decodeVlq(data, pos)")
            .addStatement("out[i] = lo")
            .addStatement("out[i + 1] = hi")
            .addStatement("out[i + 2] = (zz >>> 1) ^ -(zz & 1)")
            .addStatement("prev = hi")
            .endControlFlow()
            .addStatement("return out")
            .build());
    return vlq.build();
  }

  private static MethodSpec buildLookupMethod() {
    return MethodSpec.methodBuilder("lookup")
        .addJavadoc(
            "Returns the cached table for {@code name}, decoding (or merging leaf categories when"
                + " {@code allowContainer} is true) and caching it if absent. Unlike {@link"
                + " ConcurrentMap#computeIfAbsent}, this performs a lock-free {@link"
                + " ConcurrentMap#get} first (avoiding synchronization on hash-bucket collisions),"
                + " avoids locking or allocating a {@code ReservationNode} on misses, and avoids"
                + " recursive-update hazards when {@link #merge} resolves leaf categories.\n")
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
        .returns(int[].class)
        .addParameter(RANGE_MAP_TYPE, "map")
        .addParameter(String.class, "index")
        .addParameter(String.class, "name")
        .addParameter(boolean.class, "allowContainer")
        .addStatement("int[] table = map.get(name)")
        .beginControlFlow("if (table != null)")
        .addStatement("return table")
        .endControlFlow()
        .addStatement("int offset = findOffset(index, name)")
        .beginControlFlow("if (offset >= 0)")
        .addStatement("table = Vlq.decodeRanges(DATA, offset)")
        .nextControlFlow("else if (allowContainer && name.length() == 1)")
        .addStatement("table = makeContainer(name.charAt(0))")
        .endControlFlow()
        .beginControlFlow("if (table == null)")
        .addStatement("return null")
        .endControlFlow()
        .addStatement("int[] existing = map.putIfAbsent(name, table)")
        .addStatement("return existing != null ? existing : table")
        .build();
  }

  private static MethodSpec buildFindOffsetMethod() {
    return MethodSpec.methodBuilder("findOffset")
        .addJavadoc(
            "Scans {@code index} without allocating and returns the offset for {@code name}, or"
                + " {@code -1} if absent. Requires every entry in {@code index} to have the form"
                + " {@code \"<name>:<offset> \"} with a mandatory trailing space.\n")
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
        .returns(int.class)
        .addParameter(String.class, "index")
        .addParameter(String.class, "name")
        .addStatement("int nameLen = name.length()")
        .addStatement("int i = 0")
        .addStatement("int n = index.length()")
        .beginControlFlow("while (i < n)")
        .addStatement("int colon = index.indexOf(':', i)")
        .addStatement("int space = index.indexOf(' ', colon + 1)")
        .beginControlFlow("if (colon - i == nameLen && index.regionMatches(i, name, 0, nameLen))")
        .addStatement("int off = 0")
        .beginControlFlow("for (int j = colon + 1; j < space; j++)")
        .addStatement("off = off * 10 + (index.charAt(j) - '0')")
        .endControlFlow()
        .addStatement("return off")
        .endControlFlow()
        .addStatement("i = space + 1")
        .endControlFlow()
        .addStatement("return -1")
        .build();
  }

  private static MethodSpec buildMakeContainerMethod(
      SortedMap<String, SortedSet<String>> containers) {
    MethodSpec.Builder makeContainer =
        MethodSpec.methodBuilder("makeContainer")
            .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
            .returns(int[].class)
            .addParameter(char.class, "c")
            .beginControlFlow("switch (c)");
    for (Map.Entry<String, SortedSet<String>> entry : containers.entrySet()) {
      StringBuilder joined = new StringBuilder();
      for (String sub : entry.getValue()) {
        joined.append(sub);
      }
      makeContainer.addCode(
          "case '$L':\n  return merge($S);\n", entry.getKey().charAt(0), joined.toString());
    }
    return makeContainer.addCode("default:\n  return null;\n").endControlFlow().build();
  }

  private static MethodSpec buildMergeMethod() {
    return MethodSpec.methodBuilder("merge")
        .addJavadoc(
            "Merges pairwise-disjoint 2-letter leaf categories concatenated in {@code subcats} into"
                + " a sorted, disjoint range table with O(1) bulk-advance for contiguous"
                + " stride-1 runs. Because of bulk-advance, triple boundaries may differ slightly"
                + " from per-codepoint construction while representing the exact same codepoint"
                + " set.\n")
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
        .returns(int[].class)
        .addParameter(String.class, "subcats")
        .addStatement("int k = subcats.length() / 2")
        .addStatement("int[][] parts = new int[k][]")
        .addStatement("int[] idx = new int[k]")
        .addStatement("int[] cur = new int[k]")
        .beginControlFlow("for (int i = 0; i < k; i++)")
        .addStatement("int[] p = category(subcats.substring(i * 2, i * 2 + 2))")
        .addStatement("parts[i] = p")
        .addStatement("cur[i] = p.length > 0 ? p[0] : Integer.MAX_VALUE")
        .endControlFlow()
        .addStatement("int[] buf = new int[64 * 3]")
        .addStatement("int outLen = 0")
        .addStatement("int runStart = -1")
        .addStatement("int runLast = -1")
        .addStatement("int runStride = -1")
        .beginControlFlow("while (true)")
        .addStatement("int min = Integer.MAX_VALUE")
        .addStatement("int second = Integer.MAX_VALUE")
        .addStatement("int minIdx = -1")
        .beginControlFlow("for (int i = 0; i < k; i++)")
        .addStatement("int v = cur[i]")
        .beginControlFlow("if (v < min)")
        .addStatement("second = min")
        .addStatement("min = v")
        .addStatement("minIdx = i")
        .nextControlFlow("else if (v < second)")
        .addStatement("second = v")
        .endControlFlow()
        .endControlFlow()
        .beginControlFlow("if (minIdx < 0)")
        .addStatement("break")
        .endControlFlow()
        .addStatement("int[] p = parts[minIdx]")
        .addStatement("int pi = idx[minIdx]")
        .addStatement("int hi = p[pi + 1]")
        .addStatement("int stride = p[pi + 2]")
        .addStatement("int end = min")
        .beginControlFlow("if (stride == 1 && hi < second && hi > min)")
        .addStatement("end = hi")
        .beginControlFlow("if (runStart == -1)")
        .addStatement("runStart = min")
        .addStatement("runStride = 1")
        .nextControlFlow("else if (min == runLast + 1 && (runStride == 1 || runStride == -1))")
        .addStatement("runStride = 1")
        .nextControlFlow("else")
        .addStatement("buf = appendTriple(buf, outLen, runStart, runLast, runStride)")
        .addStatement("outLen += 3")
        .addStatement("runStart = min")
        .addStatement("runStride = 1")
        .endControlFlow()
        .addStatement("runLast = end")
        .nextControlFlow("else")
        .beginControlFlow("if (runStart == -1)")
        .addStatement("runStart = min")
        .nextControlFlow("else if (runStride == -1)")
        .addStatement("runStride = min - runLast")
        .nextControlFlow("else if (min - runLast != runStride)")
        .addStatement("buf = appendTriple(buf, outLen, runStart, runLast, runStride)")
        .addStatement("outLen += 3")
        .addStatement("runStart = min")
        .addStatement("runStride = -1")
        .endControlFlow()
        .addStatement("runLast = min")
        .endControlFlow()
        .beginControlFlow("if (end == hi)")
        .addStatement("pi += 3")
        .addStatement("idx[minIdx] = pi")
        .addStatement("cur[minIdx] = pi < p.length ? p[pi] : Integer.MAX_VALUE")
        .nextControlFlow("else")
        .addStatement("cur[minIdx] = end + stride")
        .endControlFlow()
        .endControlFlow()
        .beginControlFlow("if (runStart != -1)")
        .addStatement("buf = appendTriple(buf, outLen, runStart, runLast, runStride)")
        .addStatement("outLen += 3")
        .endControlFlow()
        .addStatement("return $T.copyOf(buf, outLen)", Arrays.class)
        .build();
  }

  private static MethodSpec buildAppendTripleMethod() {
    return MethodSpec.methodBuilder("appendTriple")
        .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
        .returns(int[].class)
        .addParameter(int[].class, "buf")
        .addParameter(int.class, "outLen")
        .addParameter(int.class, "lo")
        .addParameter(int.class, "hi")
        .addParameter(int.class, "stride")
        .beginControlFlow("if (outLen + 3 > buf.length)")
        .addStatement("buf = $T.copyOf(buf, buf.length * 2)", Arrays.class)
        .endControlFlow()
        .addStatement("buf[outLen] = lo")
        .addStatement("buf[outLen + 1] = hi")
        .addStatement("buf[outLen + 2] = stride == -1 ? 1 : stride")
        .addStatement("return buf")
        .build();
  }

  private static String buildVlqAlphabet() {
    int total = VLQ_ASCII_END - VLQ_ASCII_START + 1 - VLQ_EXCLUDED.length;
    if (total != VLQ_BASE * 2) {
      throw new AssertionError("VLQ alphabet size must be even, got " + total);
    }
    StringBuilder sb = new StringBuilder(total);
    for (int c = VLQ_ASCII_START; c <= VLQ_ASCII_END; c++) {
      if (Arrays.binarySearch(VLQ_EXCLUDED, (char) c) < 0) {
        sb.append((char) c);
      }
    }
    if (sb.length() != total) {
      throw new AssertionError("Expected " + total + " chars, got " + sb.length());
    }
    return sb.toString();
  }

  // Little-endian base-VLQ_BASE: continuation digits are in [VLQ_BASE, 2*VLQ_BASE - 1], and the
  // final (most significant) digit is in [0, VLQ_BASE - 1].
  private static void encodeVlq(StringBuilder sb, int value) {
    if (value < 0) {
      throw new IllegalArgumentException("Negative VLQ value: " + value);
    }
    while (value >= VLQ_BASE) {
      sb.append(VLQ_ALPHABET.charAt(VLQ_BASE + (value % VLQ_BASE)));
      value /= VLQ_BASE;
    }
    sb.append(VLQ_ALPHABET.charAt(value));
  }

  // Produces "<name>:<offset> " entries with a mandatory trailing space required by findOffset().
  private static String packGroup(StringBuilder data, SortedMap<String, CodepointRange> group) {
    StringBuilder index = new StringBuilder();
    for (Map.Entry<String, CodepointRange> entry : group.entrySet()) {
      String name = entry.getKey();
      if (name.indexOf(':') >= 0 || name.indexOf(' ') >= 0) {
        throw new IllegalStateException("Unexpected delimiter in table name: " + name);
      }
      int offset = data.length();
      index.append(name).append(':').append(offset).append(' ');
      encodeRangeTriples(data, entry.getValue().getTriples());
    }
    return index.toString();
  }

  // Encodes count followed by triples of: (gap << 1) | (stride != 1), (hi - lo) / stride, and
  // (when stride != 1) stride - 2.
  private static void encodeRangeTriples(StringBuilder data, List<Integer> triples) {
    int count = triples.size() / 3;
    encodeVlq(data, count);
    int prev = -1;
    for (int i = 0; i < triples.size(); i += 3) {
      int lo = triples.get(i);
      int hi = triples.get(i + 1);
      int stride = triples.get(i + 2);
      int gap = lo - prev - 1;
      if (stride == 1) {
        encodeVlq(data, gap << 1);
        encodeVlq(data, hi - lo);
      } else {
        encodeVlq(data, (gap << 1) | 1);
        encodeVlq(data, (hi - lo) / stride);
        encodeVlq(data, stride - 2);
      }
      prev = hi;
    }
  }

  // Encodes the full simple case-folding map as VLQ (lo, hi, delta) triples with zigzag-encoded
  // signed deltas:
  // - delta == 0 marks an alternating adjacent-pair run (lo <-> lo+1, lo+2 <-> lo+3, ...).
  // - delta != 0 marks a contiguous run where simpleFold(r) == r + delta for lo <= r <= hi.
  private static String encodeFoldRanges(SortedMap<Integer, Integer> foldNext) {
    List<Integer> keys = new ArrayList<>(foldNext.keySet());
    List<Integer> triples = new ArrayList<>();
    int i = 0;
    int n = keys.size();
    while (i < n) {
      int r = keys.get(i);
      int next = foldNext.get(r);
      int hi;
      int delta;
      if (next == r + 1 && Integer.valueOf(r).equals(foldNext.get(r + 1))) {
        hi = r + 1;
        i += 2;
        while (Integer.valueOf(hi + 2).equals(foldNext.get(hi + 1))
            && Integer.valueOf(hi + 1).equals(foldNext.get(hi + 2))) {
          hi += 2;
          i += 2;
        }
        delta = 0;
      } else {
        delta = next - r;
        int j = i + 1;
        while (j < n
            && keys.get(j) == keys.get(j - 1) + 1
            && foldNext.get(keys.get(j)) - keys.get(j) == delta) {
          j++;
        }
        hi = keys.get(j - 1);
        i = j;
      }
      triples.add(r);
      triples.add(hi);
      triples.add(delta);
    }
    StringBuilder data = new StringBuilder();
    encodeVlq(data, triples.size() / 3);
    int prev = -1;
    for (int t = 0; t < triples.size(); t += 3) {
      int lo = triples.get(t);
      int hi = triples.get(t + 1);
      int delta = triples.get(t + 2);
      encodeVlq(data, lo - prev - 1);
      encodeVlq(data, hi - lo);
      encodeVlq(data, (delta << 1) ^ (delta >> 31));
      prev = hi;
    }
    return data.toString();
  }

  private static String chunkedStringLiteral(String s) {
    if (s.isEmpty()) {
      return "\"\"";
    }
    StringBuilder sb = new StringBuilder(s.length() + (s.length() / STRING_CHUNK_SIZE) * 6 + 4);
    for (int i = 0; i < s.length(); i += STRING_CHUNK_SIZE) {
      if (i > 0) {
        sb.append("\n+ ");
      }
      sb.append('"').append(s, i, Math.min(i + STRING_CHUNK_SIZE, s.length())).append('"');
    }
    return sb.toString();
  }

  // Returns the short name of the given character type.
  private static String getShortName(int type) {
    return UPropertyAliases.INSTANCE.getPropertyValueName(
        UProperty.GENERAL_CATEGORY, type, UProperty.NameChoice.SHORT);
  }

  private SortedMap<Integer, Integer> generateCaseFoldOrbits() {
    SortedSetMultimap<Integer, Integer> orbits = TreeMultimap.create();

    for (int i = 0; i <= UCharacter.MAX_CODE_POINT; i++) {
      int f = UCharacter.foldCase(i, true);
      if (f == 0) {
        continue;
      }

      Set<Integer> orbit = orbits.get(f);
      orbit.add(f);
      orbit.add(i);
    }

    SortedMap<Integer, Integer> finalResult = new TreeMap<>();
    for (Map.Entry<Integer, Collection<Integer>> orbit : orbits.asMap().entrySet()) {
      SortedSet<Integer> orbitWithKey = new TreeSet<>(orbit.getValue());
      orbitWithKey.add(orbit.getKey());
      if (orbitWithKey.size() < 2) {
        continue;
      }

      int a = orbitWithKey.first();
      for (Integer i : orbitWithKey.tailSet(a + 1)) {
        finalResult.put(a, i);
        a = i;
      }
      finalResult.put(orbitWithKey.last(), orbitWithKey.first());
    }

    return finalResult;
  }

  // For every codepoint that has a canonical case folding not in codepointClass, builds
  // an exception range table. Returns null if no such exception exists.
  private CodepointRange computeFoldExceptions(String name, Set<Integer> codepointClass) {
    Set<Integer> exceptionCodepoints = new TreeSet<>();
    for (int codepoint : codepointClass) {
      if (sortedOrbits.containsKey(codepoint)) {
        int start = codepoint;
        do {
          exceptionCodepoints.add(codepoint);
          codepoint = sortedOrbits.get(codepoint);
        } while (codepoint != start);
      }
    }

    Sets.SetView<Integer> diff = Sets.difference(exceptionCodepoints, codepointClass);
    if (!diff.isEmpty()) {
      CodepointRange range = new CodepointRange(name);
      range.addAll(diff);
      range.finish();
      return range;
    }

    return null;
  }

  private static class CodepointRange {
    private final String name;
    private final List<Integer> triples = new ArrayList<>();
    private int setStart = -1;
    private int setStride = -1;
    private int lastInSet = -1;

    public CodepointRange(String name) {
      this.name = name;
    }

    public void add(int codepoint) {
      if (setStart == -1) {
        setStart = codepoint;
      } else if (setStride == -1) {
        setStride = codepoint - lastInSet;
      } else if (codepoint - lastInSet != setStride) {
        triples.add(setStart);
        triples.add(lastInSet);
        triples.add(setStride);
        setStart = codepoint;
        setStride = -1;
      }
      lastInSet = codepoint;
    }

    public void addAll(Collection<Integer> codepoints) {
      for (int i : codepoints) {
        add(i);
      }
    }

    public void finish() {
      if (setStart != -1) {
        triples.add(setStart);
        triples.add(lastInSet);
        triples.add(setStride == -1 ? 1 : setStride);
      }
    }

    public String getName() {
      return name;
    }

    public List<Integer> getTriples() {
      return triples;
    }
  }
}
