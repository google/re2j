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
import java.util.function.Function;
import javax.lang.model.element.Modifier;

/**
 * Generates Unicode data tables for RE2J. The output of this program should be written to {@code
 * UnicodeTables.java}. Code is google-java-formatted before being emitted.
 */
public class UnicodeTablesGenerator {
  private static final TypeName RANGE_MAP_TYPE =
      ParameterizedTypeName.get(ConcurrentMap.class, String.class, int[].class);
  private static final TypeName RANGE_CONCURRENT_HASHMAP_TYPE =
      ParameterizedTypeName.get(ConcurrentHashMap.class, String.class, int[].class);
  private static final TypeName RANGE_FACTORY_TYPE =
      ParameterizedTypeName.get(Function.class, String.class, int[].class);

  // Represents the final output type.
  private final TypeSpec.Builder unicodeTables =
      TypeSpec.classBuilder("UnicodeTables").addModifiers(Modifier.FINAL);

  private final SortedMap<Integer, Integer> sortedOrbits = generateCaseFoldOrbits();

  public static void main(String[] args) {
    new UnicodeTablesGenerator();
  }

  public UnicodeTablesGenerator() {
    Map<String, CodepointRange> containers = new HashMap<>();

    // Maps category (e.g. Punctuation, dash) to ranges of codepoints in that category.
    Map<Integer, CodepointRange> ranges = new HashMap<>();

    // Maps script (e.g. Latin) to ranges of codepoints in that script.
    Map<Integer, CodepointRange> scriptRanges = new HashMap<>();

    // A map of UScript -> sorted(symbol) for generating script fold exceptions.
    SortedSetMultimap<Integer, Integer> scriptMap = TreeMultimap.create();

    // A map of UCharacter.getType() -> sorted(symbol).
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
      String containerName = shortName.substring(0, 1);

      int script = UScript.getScript(i);
      scriptMap.put(script, i);
      CodepointRange range = ranges.computeIfAbsent(type, key -> new CodepointRange(shortName));
      CodepointRange containerRange =
          containers.computeIfAbsent(containerName, CodepointRange::new);
      CodepointRange scriptRange =
          scriptRanges.computeIfAbsent(script, key -> new CodepointRange(UScript.getName(key)));

      categoryMap.put(type, i);
      containerRange.add(i);
      range.add(i);
      scriptRange.add(i);
    }

    // Emit a self-contained compact case-folding table in a nested class so referencing
    // FOLD_RANGES does not trigger initialization of the outer UnicodeTables class (allowing
    // R8/ProGuard to dead-code-eliminate unused category/script tables) and does not depend
    // on the host JVM's Character.toLowerCase/toUpperCase Unicode version.
    {
      TypeSpec.Builder caseOrbitClass =
          TypeSpec.classBuilder("CaseOrbit").addModifiers(Modifier.STATIC, Modifier.FINAL);
      caseOrbitClass.addField(
          FieldSpec.builder(int.class, "MIN_FOLD", Modifier.STATIC, Modifier.FINAL)
              .initializer("0x$L", String.format("%04X", sortedOrbits.firstKey()))
              .build());
      caseOrbitClass.addField(
          FieldSpec.builder(int.class, "MAX_FOLD", Modifier.STATIC, Modifier.FINAL)
              .initializer("0x$L", String.format("%04X", sortedOrbits.lastKey()))
              .build());
      caseOrbitClass.addField(
          FieldSpec.builder(int[].class, "FOLD_RANGES", Modifier.STATIC, Modifier.FINAL)
              .initializer("make_foldRanges()")
              .build());
      caseOrbitClass.addMethod(
          MethodSpec.methodBuilder("make_foldRanges")
              .returns(int[].class)
              .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
              .addCode("return $L;", buildFoldRangesInitializer(sortedOrbits))
              .build());
      caseOrbitClass.addMethod(
          MethodSpec.constructorBuilder().addModifiers(Modifier.PRIVATE).build());
      unicodeTables.addType(caseOrbitClass.build());
    }

    // Emit make_* methods for categories, containers, and scripts (without static fields, so tables
    // are constructed lazily on demand via switch + ConcurrentMap caches).
    for (CodepointRange r : ranges.values()) {
      r.finish();
      addMakeMethod(r);
    }

    for (CodepointRange container : containers.values()) {
      container.finish();
      addMakeMethod(container);
    }

    for (CodepointRange script : scriptRanges.values()) {
      script.finish();
      addMakeMethod(script);
    }

    // Categories lookup (e.g. "Lm" -> make_Lm(), "L" -> make_L()).
    {
      MethodSpec.Builder makeCategory =
          MethodSpec.methodBuilder("makeCategory")
              .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
              .returns(int[].class)
              .addParameter(String.class, "name")
              .beginControlFlow("switch (name)");

      for (int category : ranges.keySet()) {
        String shortName = getShortName(category);
        makeCategory.addCode("case $S:\n  return make_$L();\n", shortName, shortName);
      }
      for (String containerName : containers.keySet()) {
        makeCategory.addCode("case $S:\n  return make_$L();\n", containerName, containerName);
      }
      makeCategory.addCode("default:\n  return null;\n").endControlFlow();
      unicodeTables.addMethod(makeCategory.build());
      addCachedLookup("categories", "category", "makeCategory");
    }

    // Scripts lookup (e.g. "Katakana" -> make_Katakana()).
    {
      MethodSpec.Builder makeScript =
          MethodSpec.methodBuilder("makeScript")
              .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
              .returns(int[].class)
              .addParameter(String.class, "name")
              .beginControlFlow("switch (name)");

      for (int script : scriptRanges.keySet()) {
        String scriptName = UScript.getName(script);
        makeScript.addCode("case $S:\n  return make_$L();\n", scriptName, scriptName);
      }
      makeScript.addCode("default:\n  return null;\n").endControlFlow();
      unicodeTables.addMethod(makeScript.build());
      addCachedLookup("scripts", "script", "makeScript");
    }

    // Fold scripts lookup.
    {
      MethodSpec.Builder makeFoldScript =
          MethodSpec.methodBuilder("makeFoldScript")
              .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
              .returns(int[].class)
              .addParameter(String.class, "name")
              .beginControlFlow("switch (name)");

      for (Integer script : scriptMap.keySet()) {
        String name = UScript.getName(script);
        if (addFoldExceptions("fold" + name, scriptMap.get(script))) {
          makeFoldScript.addCode("case $S:\n  return make_fold$L();\n", name, name);
        }
      }
      makeFoldScript.addCode("default:\n  return null;\n").endControlFlow();
      unicodeTables.addMethod(makeFoldScript.build());
      addCachedLookup("foldScript", "foldScript", "makeFoldScript");
    }

    // Fold categories lookup.
    {
      MethodSpec.Builder makeFoldCategory =
          MethodSpec.methodBuilder("makeFoldCategory")
              .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
              .returns(int[].class)
              .addParameter(String.class, "name")
              .beginControlFlow("switch (name)");

      for (Integer category : categoryMap.keySet()) {
        String name = getShortName(category);
        if (addFoldExceptions("fold" + name, categoryMap.get(category))) {
          makeFoldCategory.addCode("case $S:\n  return make_fold$L();\n", name, name);
        }
      }
      makeFoldCategory.addCode("default:\n  return null;\n").endControlFlow();
      unicodeTables.addMethod(makeFoldCategory.build());
      addCachedLookup("foldCategories", "foldCategory", "makeFoldCategory");
    }

    unicodeTables.addMethod(
        MethodSpec.methodBuilder("computeIfAbsent")
            .addJavadoc(
                "Returns the cached table for {@code name}, computing and caching it via {@code"
                    + " factory} if absent. Unlike {@link ConcurrentMap#computeIfAbsent}, this"
                    + " performs a lock-free {@link ConcurrentMap#get} first (avoiding"
                    + " synchronization on hash-bucket collisions) and avoids locking or allocating"
                    + " a {@code ReservationNode} when {@code factory} returns {@code null} (which"
                    + " is common when probing for script names in {@code categories} or looking up"
                    + " fold tables).\n")
            .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
            .returns(int[].class)
            .addParameter(RANGE_MAP_TYPE, "map")
            .addParameter(String.class, "name")
            .addParameter(RANGE_FACTORY_TYPE, "factory")
            .addStatement("int[] table = map.get(name)")
            .beginControlFlow("if (table != null)")
            .addStatement("return table")
            .endControlFlow()
            .addStatement("table = factory.apply(name)")
            .beginControlFlow("if (table == null)")
            .addStatement("return null")
            .endControlFlow()
            .addStatement("int[] existing = map.putIfAbsent(name, table)")
            .addStatement("return existing != null ? existing : table")
            .build());

    // No instantiating this class!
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

  // Returns the short name of the given character type.
  private static String getShortName(int type) {
    return UPropertyAliases.INSTANCE.getPropertyValueName(
        UProperty.GENERAL_CATEGORY, type, UProperty.NameChoice.SHORT);
  }

  private void addCachedLookup(String cacheFieldName, String lookupMethodName, String factoryName) {
    unicodeTables.addField(
        FieldSpec.builder(
                RANGE_MAP_TYPE, cacheFieldName, Modifier.PRIVATE, Modifier.STATIC, Modifier.FINAL)
            .initializer("new $T()", RANGE_CONCURRENT_HASHMAP_TYPE)
            .build());
    unicodeTables.addMethod(
        MethodSpec.methodBuilder(lookupMethodName)
            .addModifiers(Modifier.STATIC)
            .returns(int[].class)
            .addParameter(String.class, "name")
            .addStatement(
                "return computeIfAbsent($L, name, UnicodeTables::$L)", cacheFieldName, factoryName)
            .build());
  }

  private String addMakeMethod(CodepointRange r) {
    String name = "make_" + r.getName();
    unicodeTables.addMethod(
        MethodSpec.methodBuilder(name)
            .returns(int[].class)
            .addModifiers(Modifier.PRIVATE, Modifier.STATIC)
            .addCode("return $L;", r.getInitializer())
            .build());
    return name;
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

  // Encodes the full simple case-folding map as a flat int[] of (lo, hi, delta) triples:
  // - delta == 0 marks an alternating adjacent-pair run (lo <-> lo+1, lo+2 <-> lo+3, ...).
  // - delta != 0 marks a contiguous run where simpleFold(r) == r + delta for lo <= r <= hi.
  private static String buildFoldRangesInitializer(SortedMap<Integer, Integer> foldNext) {
    List<Integer> keys = new ArrayList<>(foldNext.keySet());
    StringBuilder builder = new StringBuilder("new int[] {\n");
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
      builder.append(String.format("0x%04X, 0x%04X, %d,\n", r, hi, delta));
    }
    builder.append("}");
    return builder.toString();
  }

  // For every codepoint that has a canonical case folding not in codepointClass, emits
  // an exception rule. Returns true if such an exception rule was generated.
  private boolean addFoldExceptions(String name, Set<Integer> codepointClass) {
    Set<Integer> exceptionCodepoints = new TreeSet<>();
    // Each entry is a script ID -> sorted collection of all codepoints in that script.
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
      addMakeMethod(range);
      return true;
    }

    return false;
  }

  private static class CodepointRange {
    private final String name;
    private final StringBuilder builder;
    private int setStart = -1;
    private int setStride = -1;
    private int lastInSet = -1;

    public CodepointRange(String name) {
      this.name = name;
      this.builder = new StringBuilder("new int[] {\n");
    }

    public void add(int codepoint) {
      if (setStart == -1) {
        setStart = codepoint;
      } else if (setStride == -1) {
        setStride = codepoint - lastInSet;
      } else if (codepoint - lastInSet != setStride) {
        // gotta start a new set
        builder.append(String.format("0x%04X, 0x%04X, %d,\n", setStart, lastInSet, setStride));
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
        builder.append(
            String.format(
                "0x%04X, 0x%04X, %d,\n", setStart, lastInSet, setStride == -1 ? 1 : setStride));
      }
      builder.append("}");
    }

    public String getName() {
      return name;
    }

    public String getInitializer() {
      return builder.toString();
    }
  }
}
