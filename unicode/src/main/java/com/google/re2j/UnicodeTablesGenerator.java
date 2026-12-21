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
 * S}, {@code Z}) are omitted and computed lazily by {@code UnicodeTableUtils} from their leaf
 * subcategories.
 */
public class UnicodeTablesGenerator {

  private static final int VLQ_ASCII_START = 32;
  private static final int VLQ_ASCII_END = 126;
  // Must remain sorted ascending; kept in sync with UnicodeTableUtils.decodeDigit().
  private static final String VLQ_EXCLUDED = "\"'<>\\";
  private static final int VLQ_BASE =
      (VLQ_ASCII_END - VLQ_ASCII_START + 1 - VLQ_EXCLUDED.length()) / 2;


  private static final String VLQ_ALPHABET = buildVlqAlphabet();
  // Leaves room for indentation, `+ ""`, and trailing `;` inside nested classes under 100 columns.
  private static final int STRING_CHUNK_SIZE = 80;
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

    addIndexConstant("CATEGORY_INDEX", categoryIndex);
    addIndexConstant("SCRIPT_INDEX", scriptIndex);
    addIndexConstant("FOLD_CATEGORY_INDEX", foldCategoryIndex);
    addIndexConstant("FOLD_SCRIPT_INDEX", foldScriptIndex);
    unicodeTables.addField(
        stringConstantFieldBuilder("DATA", data.toString(), /* splitBeforeSpace= */ false)
            .addJavadoc(
                "Packed range tables for all leaf categories, scripts, fold categories, and fold"
                    + " scripts, indexed by {@code *_INDEX}. Each table is stored as little-endian"
                    + " base-45 VLQ integers over printable ASCII ({@code [32, 126]} excluding"
                    + " {@code \"}, {@code '}, {@code <}, {@code >}, and {@code \\}), encoding a"
                    + " count followed by delta-encoded {@code (lo, hi, stride)} triples. Decoded"
                    + " on demand by {@link UnicodeTableUtils#lookup} (via {@code"
                    + " decodeRanges}).\n")
            .build());

    unicodeTables.addType(
        buildCaseOrbitClass(sortedOrbits.firstKey(), sortedOrbits.lastKey(), foldRangesData));

    unicodeTables.addMethod(buildCategoryMethod());
    addLookupEntryPoint("script", "scripts", "SCRIPT_INDEX");
    addLookupEntryPoint("foldScript", "foldScript", "FOLD_SCRIPT_INDEX");
    addLookupEntryPoint("foldCategory", "foldCategories", "FOLD_CATEGORY_INDEX");
    unicodeTables.addMethod(buildContainerSubcategoriesMethod(containers));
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

  private void addIndexConstant(String name, String value) {
    unicodeTables.addField(
        stringConstantFieldBuilder(name, value, /* splitBeforeSpace= */ true).build());
  }

  private static FieldSpec.Builder stringConstantFieldBuilder(
      String name, String value, boolean splitBeforeSpace) {
    if (value.length() > MAX_JVM_STRING_LITERAL_BYTES) {
      throw new IllegalStateException(
          name + " length " + value.length() + " exceeds JVM CONSTANT_Utf8 limit");
    }
    return FieldSpec.builder(String.class, name, Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
        .initializer("$L", chunkedStringLiteral(value, splitBeforeSpace));
  }

  private static MethodSpec buildCategoryMethod() {
    return MethodSpec.methodBuilder("category")
        .addModifiers(Modifier.STATIC)
        .returns(int[].class)
        .addParameter(String.class, "name")
        .addStatement(
            "int[] table = UnicodeTableUtils.lookup(categories, DATA, CATEGORY_INDEX, name)")
        .beginControlFlow("if (table != null)")
        .addStatement("return table")
        .endControlFlow()
        .addStatement("String subcats = containerSubcategories(name)")
        .beginControlFlow("if (subcats == null)")
        .addStatement("return null")
        .endControlFlow()
        .addStatement(
            "return UnicodeTableUtils.mergeAndCache("
                + "categories, DATA, CATEGORY_INDEX, name, subcats)")
        .build();
  }

  private void addLookupEntryPoint(String methodName, String cacheField, String indexField) {
    unicodeTables.addMethod(
        MethodSpec.methodBuilder(methodName)
            .addModifiers(Modifier.STATIC)
            .returns(int[].class)
            .addParameter(String.class, "name")
            .addStatement(
                "return UnicodeTableUtils.lookup($L, DATA, $L, name)", cacheField, indexField)
            .build());
  }

  private static MethodSpec buildContainerSubcategoriesMethod(
      SortedMap<String, SortedSet<String>> containers) {
    MethodSpec.Builder method =
        MethodSpec.methodBuilder("containerSubcategories")
            .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
            .returns(String.class)
            .addParameter(String.class, "name")
            .beginControlFlow("if (name.length() != 1)")
            .addStatement("return null")
            .endControlFlow()
            .beginControlFlow("switch (name.charAt(0))");
    containers.forEach((container, subcats) ->
        method.addCode(
            "case '$L':\n  return $S;\n", container.charAt(0), String.join("", subcats)));
    return method.addCode("default:\n  return null;\n").endControlFlow().build();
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
            stringConstantFieldBuilder("DATA", foldRangesData, /* splitBeforeSpace= */ false)
                .addJavadoc(
                    "Packed Unicode simple case-folding orbit ranges used to initialize {@link"
                        + " #FOLD_RANGES}. Uses the same base-45 VLQ encoding as {@link"
                        + " UnicodeTables#DATA}, storing delta-encoded {@code (lo, hi, delta)}"
                        + " triples with zigzag-encoded signed deltas. Decoded by {@link"
                        + " UnicodeTableUtils#decodeFoldRanges}.\n")
                .build())
        .addField(
            FieldSpec.builder(int[].class, "FOLD_RANGES", Modifier.STATIC, Modifier.FINAL)
                .initializer("UnicodeTableUtils.decodeFoldRanges(DATA)")
                .build())
        .addMethod(MethodSpec.constructorBuilder().addModifiers(Modifier.PRIVATE).build())
        .build();
  }

  private static String buildVlqAlphabet() {
    int total = VLQ_ASCII_END - VLQ_ASCII_START + 1 - VLQ_EXCLUDED.length();
    if (total != VLQ_BASE * 2) {
      throw new AssertionError("VLQ alphabet size must be even, got " + total);
    }
    StringBuilder sb = new StringBuilder(total);
    for (int c = VLQ_ASCII_START; c <= VLQ_ASCII_END; c++) {
      if (VLQ_EXCLUDED.indexOf(c) < 0) {
        sb.append((char) c);
      }
    }
    if (sb.length() != total) {
      throw new AssertionError("Expected " + total + " chars, got " + sb.length());
    }
    return sb.toString();
  }

  // Little-endian base-VLQ_BASE: continuation digits are in [0, VLQ_BASE - 1], and the final
  // (most significant) digit is in [VLQ_BASE, 2*VLQ_BASE - 1].
  private static void encodeVlq(StringBuilder sb, int value) {
    if (value < 0) {
      throw new IllegalArgumentException("Negative VLQ value: " + value);
    }
    while (value >= VLQ_BASE) {
      sb.append(VLQ_ALPHABET.charAt(value % VLQ_BASE));
      value /= VLQ_BASE;
    }
    sb.append(VLQ_ALPHABET.charAt(VLQ_BASE + value));
  }

  // Produces " <name>:<offset> ..." with leading and trailing spaces required by UnicodeTableUtils.
  private static String packGroup(StringBuilder data, SortedMap<String, CodepointRange> group) {
    StringBuilder index = new StringBuilder(" ");
    group.forEach((name, range) -> {
      if (name.contains(":") || name.contains(" ")) {
        throw new IllegalStateException("Unexpected delimiter in table name: " + name);
      }
      int offset = data.length();
      index.append(name).append(':').append(offset).append(' ');
      encodeRangeTriples(data, range.getTriples());
    });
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

  private static String chunkedStringLiteral(String s, boolean splitBeforeSpace) {
    StringBuilder sb = new StringBuilder(s.length() + (s.length() / STRING_CHUNK_SIZE) * 6 + 4);
    int i = 0;
    do {
      int end = Math.min(i + STRING_CHUNK_SIZE, s.length());
      if (splitBeforeSpace && end < s.length()) {
        int space = s.lastIndexOf(' ', end);
        if (space > i) {
          end = space;
        }
      }
      if (i > 0) {
        sb.append("\n+ ");
      }
      sb.append('"').append(s, i, end).append('"');
      i = end;
    } while (i < s.length());
    return sb.toString();
  }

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
