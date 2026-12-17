/*
 * Copyright (c) 2020 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
package com.google.re2j;

import static com.google.common.truth.Truth.assertWithMessage;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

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
