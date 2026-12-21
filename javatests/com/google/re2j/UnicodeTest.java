/*
 * Copyright (c) 2020 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
package com.google.re2j;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

import com.google.common.collect.ImmutableList;
import com.google.testing.junit.testparameterinjector.TestParameter;
import com.google.testing.junit.testparameterinjector.TestParameterInjector;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(TestParameterInjector.class)
public class UnicodeTest {

  @Test
  public void testFoldConstants() {
    int last = -1;
    for (int i = 0; i <= Unicode.MAX_RUNE; i++) {
      if (Unicode.simpleFold(i) == i) {
        continue;
      }
      if (last == -1) {
        assertWithMessage("MIN_FOLD=#%s should be #%s", hex(Unicode.MIN_FOLD), hex(i))
            .that(Unicode.MIN_FOLD)
            .isEqualTo(i);
      }
      last = i;
    }
    assertWithMessage("MAX_FOLD=#%s should be #%s", hex(Unicode.MAX_FOLD), hex(last))
        .that(Unicode.MAX_FOLD)
        .isEqualTo(last);
  }

  @Test
  public void testEqualsIgnoreCase() {
    List<EqualsIgnoreCaseTest> testCases = new ArrayList<EqualsIgnoreCaseTest>();

    for (int r = 'a'; r <= 'z'; r++) {
      int u = r - ('a' - 'A');
      testCases.add(new EqualsIgnoreCaseTest(r, r, true));
      testCases.add(new EqualsIgnoreCaseTest(u, u, true));
      testCases.add(new EqualsIgnoreCaseTest(r, u, true));
      testCases.add(new EqualsIgnoreCaseTest(u, r, true));
    }

    testCases.add(new EqualsIgnoreCaseTest('{', '{', true));
    testCases.add(new EqualsIgnoreCaseTest('é', 'É', true));
    testCases.add(new EqualsIgnoreCaseTest('Ú', 'ú', true));
    testCases.add(new EqualsIgnoreCaseTest('\u212A', 'K', true));
    testCases.add(new EqualsIgnoreCaseTest('\u212A', 'k', true));
    // Alternating adjacent-pair range (delta == 0 in FOLD_RANGES): U+0100..U+012F.
    testCases.add(new EqualsIgnoreCaseTest('\u0100', '\u0101', true));
    testCases.add(new EqualsIgnoreCaseTest('\u0101', '\u0100', true));
    testCases.add(new EqualsIgnoreCaseTest('\u0102', '\u0103', true));
    testCases.add(new EqualsIgnoreCaseTest('\u0103', '\u0102', true));

    testCases.add(new EqualsIgnoreCaseTest('\u212A', 'a', false));
    testCases.add(new EqualsIgnoreCaseTest('ü', 'ű', false));
    testCases.add(new EqualsIgnoreCaseTest('b', 'k', false));
    testCases.add(new EqualsIgnoreCaseTest('C', 'x', false));
    testCases.add(new EqualsIgnoreCaseTest('/', '_', false));
    testCases.add(new EqualsIgnoreCaseTest('d', ')', false));
    testCases.add(new EqualsIgnoreCaseTest('@', '`', false));

    for (EqualsIgnoreCaseTest testCase : testCases) {
      assertWithMessage(
              "%s should %sbe equal to %s",
              (char) testCase.r1, testCase.shouldMatch ? "" : "not ", (char) testCase.r2)
          .that(Unicode.equalsIgnoreCase(testCase.r1, testCase.r2))
          .isEqualTo(testCase.shouldMatch);
    }
  }

  private static String hex(int r) {
    return String.format("%04X", r);
  }

  private enum ContainerCategory {
    C("Cc", "Cf", "Co", "Cs"),
    L("Ll", "Lm", "Lo", "Lt", "Lu"),
    M("Mc", "Me", "Mn"),
    N("Nd", "Nl", "No"),
    P("Pc", "Pd", "Pe", "Pf", "Pi", "Po", "Ps"),
    S("Sc", "Sk", "Sm", "So"),
    Z("Zl", "Zp", "Zs");

    private final ImmutableList<String> leaves;

    ContainerCategory(String... leaves) {
      this.leaves = ImmutableList.copyOf(leaves);
    }
  }

  @Test
  public void testContainerCategoriesMatchLeafUnions(@TestParameter ContainerCategory container) {
    BitSet expected = new BitSet(Unicode.MAX_RUNE + 1);
    for (String leafName : container.leaves) {
      int[] leaf = UnicodeTables.category(leafName);
      assertValidRangeTable(leafName, leaf);
      assertWithMessage("%s", leafName)
          .that(UnicodeTables.category(leafName))
          .isSameInstanceAs(leaf);
      addRangeTable(expected, leaf);
    }
    int[] merged = UnicodeTables.category(container.name());
    assertValidRangeTable(container.name(), merged);
    assertWithMessage("%s", container)
        .that(UnicodeTables.category(container.name()))
        .isSameInstanceAs(merged);
    BitSet actual = new BitSet(Unicode.MAX_RUNE + 1);
    addRangeTable(actual, merged);
    assertWithMessage("Mismatch for container %s", container).that(actual).isEqualTo(expected);
  }

  @Test
  public void testScriptTablesValidAndCached(
      @TestParameter({
            "Adlam",
            "Common",
            "Greek",
            "Inherited",
            "Latin",
            "Unknown",
            "Zanabazar_Square"
          })
          String script) {
    int[] table = UnicodeTables.script(script);
    assertValidRangeTable(script, table);
    assertWithMessage("%s", script).that(UnicodeTables.script(script)).isSameInstanceAs(table);
  }

  @Test
  public void testFoldCategoryTablesValidAndCached(
      @TestParameter({"Ll", "Lt", "Lu", "Mn"}) String foldCategory) {
    int[] table = UnicodeTables.foldCategory(foldCategory);
    assertValidRangeTable(foldCategory, table);
    assertWithMessage("%s", foldCategory)
        .that(UnicodeTables.foldCategory(foldCategory))
        .isSameInstanceAs(table);
  }

  @Test
  public void testFoldScriptTablesValidAndCached(
      @TestParameter({"Common", "Greek", "Inherited"}) String foldScript) {
    int[] table = UnicodeTables.foldScript(foldScript);
    assertValidRangeTable(foldScript, table);
    assertWithMessage("%s", foldScript)
        .that(UnicodeTables.foldScript(foldScript))
        .isSameInstanceAs(table);
  }

  @Test
  public void testUnknownAndMalformedTableNamesReturnNull(
      @TestParameter({
            "",
            "X",
            "Lat",
            "Cc:0",
            "Cc Cf",
            "Cc:0 Cf",
            "Ll:107",
            "Ll ",
            "NotATable",
            ":"
          })
          String name) {
    assertWithMessage("category(%s)", name).that(UnicodeTables.category(name)).isNull();
    assertWithMessage("script(%s)", name).that(UnicodeTables.script(name)).isNull();
    assertWithMessage("foldCategory(%s)", name).that(UnicodeTables.foldCategory(name)).isNull();
    assertWithMessage("foldScript(%s)", name).that(UnicodeTables.foldScript(name)).isNull();
  }

  @Test
  public void testCrossKindTableNamesReturnNull() {
    assertThat(UnicodeTables.category("Latin")).isNull();
    assertThat(UnicodeTables.script("L")).isNull();
    assertThat(UnicodeTables.foldCategory("L")).isNull();
    assertThat(UnicodeTables.foldScript("Latin")).isNull();
  }

  @Test
  public void testCaseOrbitFoldRangesInvariants() {
    int[] foldRanges = UnicodeTables.CaseOrbit.FOLD_RANGES;
    assertWithMessage("FOLD_RANGES").that(foldRanges).isNotEmpty();
    assertWithMessage("FOLD_RANGES length mod 3").that(foldRanges.length % 3).isEqualTo(0);
    int prevHi = -1;
    for (int i = 0; i < foldRanges.length; i += 3) {
      int lo = foldRanges[i];
      int hi = foldRanges[i + 1];
      int delta = foldRanges[i + 2];
      assertWithMessage("foldRanges lo > prevHi").that(lo).isGreaterThan(prevHi);
      assertWithMessage("foldRanges lo <= hi").that(lo).isAtMost(hi);
      assertWithMessage("foldRanges hi <= MAX_RUNE").that(hi).isAtMost(Unicode.MAX_RUNE);
      if (delta == 0) {
        assertWithMessage("foldRanges even pair count").that((hi - lo) % 2).isEqualTo(1);
      } else {
        assertWithMessage("foldRanges lo + delta >= 0").that(lo + delta).isAtLeast(0);
        assertWithMessage("foldRanges hi + delta <= MAX_RUNE")
            .that(hi + delta)
            .isAtMost(Unicode.MAX_RUNE);
      }
      prevHi = hi;
    }
  }

  private static void assertValidRangeTable(String name, int[] table) {
    assertWithMessage("%s non-null", name).that(table).isNotNull();
    assertWithMessage("%s length mod 3", name).that(table.length % 3).isEqualTo(0);
    int prevHi = -1;
    for (int i = 0; i < table.length; i += 3) {
      int lo = table[i];
      int hi = table[i + 1];
      int stride = table[i + 2];
      assertWithMessage("%s lo > prevHi", name).that(lo).isGreaterThan(prevHi);
      assertWithMessage("%s lo <= hi", name).that(lo).isAtMost(hi);
      assertWithMessage("%s hi <= MAX_RUNE", name).that(hi).isAtMost(Unicode.MAX_RUNE);
      assertWithMessage("%s stride >= 1", name).that(stride).isAtLeast(1);
      assertWithMessage("%s (hi - lo) mod stride", name).that((hi - lo) % stride).isEqualTo(0);
      prevHi = hi;
    }
  }

  private static void addRangeTable(BitSet bits, int[] table) {
    for (int i = 0; i < table.length; i += 3) {
      int lo = table[i];
      int hi = table[i + 1];
      int stride = table[i + 2];
      for (int cp = lo; cp <= hi; cp += stride) {
        bits.set(cp);
      }
    }
  }

  // EqualsIgnoreCaseTest wraps test case parameters for testEqualsIgnoreCase().
  private static class EqualsIgnoreCaseTest {
    private final int r1;
    private final int r2;
    private final boolean shouldMatch;

    EqualsIgnoreCaseTest(int r1, int r2, boolean shouldMatch) {
      this.r1 = r1;
      this.r2 = r2;
      this.shouldMatch = shouldMatch;
    }
  }

  // TODO(user): tests for:
  //
  // boolean isUpper(int r);
  // boolean isLower(int r);
  // boolean isTitle(int r);
  // boolean isPrint(int r);
  // int to(int _case, int r, int[][] caseRange);
  // int toUpper(int r);
  // int toLower(int r);
  // int simpleFold(int r);

}
