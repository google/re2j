/*
 * Copyright (c) 2020 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
// Many of these were derived from the corresponding Go functions in
// http://code.google.com/p/go/source/browse/src/pkg/unicode/letter.go

package com.google.re2j;

/**
 * Utilities for dealing with Unicode better than Java does.
 *
 * @author adonovan@google.com (Alan Donovan)
 */
class Unicode {

  // The highest legal rune value.
  static final int MAX_RUNE = 0x10FFFF;

  // The highest legal ASCII value.
  static final int MAX_ASCII = 0x7f;

  // The highest legal Latin-1 value.
  static final int MAX_LATIN1 = 0xFF;

  // Minimum and maximum runes involved in folding.
  // Checked during test.
  static final int MIN_FOLD = 0x0041;
  static final int MAX_FOLD = 0x1044f;

  // is32 uses binary search to test whether rune is in the specified
  // flat array of 32-bit range triples [lo, hi, stride, ...].
  private static boolean is32(int[] ranges, int r) {
    // binary search over ranges
    for (int lo = 0, hi = ranges.length; lo < hi; ) {
      int d = hi - lo;
      // d is a multiple of 3: if d = 6k, d >>> 1 = 3k; if d = 6k + 3, (d >>> 1) - 1 = 3k.
      int m = lo + (d >>> 1) - (d & 1);
      int rangeLo = ranges[m];
      int rangeHi = ranges[m + 1];
      if (rangeLo <= r && r <= rangeHi) {
        return ((r - rangeLo) % ranges[m + 2]) == 0;
      }
      if (r < rangeLo) {
        hi = m;
      } else {
        lo = m + 3;
      }
    }
    return false;
  }

  // is tests whether rune is in the specified table of ranges.
  private static boolean is(int[] ranges, int r) {
    // common case: rune is ASCII or Latin-1, so use linear search.
    if (r <= MAX_LATIN1) {
      for (int i = 0; i < ranges.length; i += 3) {
        int lo = ranges[i];
        int hi = ranges[i + 1];
        if (r > hi) {
          continue;
        }
        if (r < lo) {
          return false;
        }
        return ((r - lo) % ranges[i + 2]) == 0;
      }
      return false;
    }
    return ranges.length > 0 && r >= ranges[0] && is32(ranges, r);
  }

  // isUpper reports whether the rune is an upper case letter.
  static boolean isUpper(int r) {
    // See comment in isGraphic.
    if (r <= MAX_LATIN1) {
      return Character.isUpperCase((char) r);
    }
    return is(UnicodeTables.Upper, r);
  }

  // isPrint reports whether the rune is printable (Unicode L/M/N/P/S or ' ').
  static boolean isPrint(int r) {
    if (r <= MAX_LATIN1) {
      return (r >= 0x20 && r < 0x7F) || (r >= 0xA1 && r != 0xAD);
    }
    return is(UnicodeTables.L, r)
        || is(UnicodeTables.M, r)
        || is(UnicodeTables.N, r)
        || is(UnicodeTables.P, r)
        || is(UnicodeTables.S, r);
  }

  private static boolean inCaseOrbit(int r) {
    return r >= 0
        && r < UnicodeTables.CaseOrbit.CASE_ORBIT.length
        && UnicodeTables.CaseOrbit.CASE_ORBIT[r] != 0;
  }

  // simpleFold iterates over Unicode code points equivalent under
  // the Unicode-defined simple case folding.  Among the code points
  // equivalent to rune (including rune itself), SimpleFold returns the
  // smallest r >= rune if one exists, or else the smallest r >= 0.
  //
  // For example:
  //      SimpleFold('A') = 'a'
  //      SimpleFold('a') = 'A'
  //
  //      SimpleFold('K') = 'k'
  //      SimpleFold('k') = '\u212A' (Kelvin symbol, K)
  //      SimpleFold('\u212A') = 'K'
  //
  //      SimpleFold('1') = '1'
  //
  // Derived from Go's unicode.SimpleFold.
  //
  static int simpleFold(int r) {
    // Consult caseOrbit table for special cases.
    if (inCaseOrbit(r)) {
      return UnicodeTables.CaseOrbit.CASE_ORBIT[r];
    }
    if (r > MAX_FOLD) {
      return r;
    }

    // No folding specified.  This is a one- or two-element
    // equivalence class containing rune and toLower(rune)
    // and toUpper(rune) if they are different from rune.
    // A mapping is only followed when the partner is also within MAX_FOLD,
    // absent from CASE_ORBIT, and maps back to rune: every walk that
    // consults simpleFold (class-range folding, literal canonicalization,
    // case-insensitive comparison) assumes its next-pointer graph cycles
    // back to the walk's start, and CharClass.appendFoldedRange skips
    // folding above MAX_FOLD.  Runes whose asymmetric case mappings
    // postdate the table's Unicode version (e.g. U+1C80..U+1C88, Cyrillic
    // historic letters, Unicode 9.0 vs tables at 6.0) or whose symmetric
    // mappings lie above MAX_FOLD (e.g. U+1E900..U+1E943, Adlam) are
    // fold-inert instead.
    int l = Characters.toLowerCase(r);
    if (l != r && l <= MAX_FOLD && !inCaseOrbit(l) && Characters.toUpperCase(l) == r) {
      return l;
    }
    int u = Characters.toUpperCase(r);
    if (u != r && u <= MAX_FOLD && !inCaseOrbit(u) && Characters.toLowerCase(u) == r) {
      return u;
    }
    return r;
  }

  // equalsIgnoreCase performs case-insensitive equality comparison
  // on the given runes |r1| and |r2|, with special consideration
  // for the likely scenario where both runes are ASCII characters.
  // If non-ASCII, Unicode case folding will be performed on |r1|
  // to compare it to |r2|.
  // -1 is interpreted as the end-of-file mark.
  static boolean equalsIgnoreCase(int r1, int r2) {
    // Runes already match, or one of them is EOF
    if (r1 < 0 || r2 < 0 || r1 == r2) {
      return true;
    }

    // Fast path for the common case where both runes are ASCII characters.
    // Coerces both runes to lowercase if applicable.
    if (r1 <= MAX_ASCII && r2 <= MAX_ASCII) {
      if ('A' <= r1 && r1 <= 'Z') {
        r1 |= 0x20;
      }

      if ('A' <= r2 && r2 <= 'Z') {
        r2 |= 0x20;
      }

      return r1 == r2;
    }

    // Fall back to full Unicode case folding otherwise.
    // Invariant: r1 must be non-negative
    for (int r = Unicode.simpleFold(r1); r != r1; r = Unicode.simpleFold(r)) {
      if (r == r2) {
        return true;
      }
    }

    return false;
  }

  private Unicode() {} // uninstantiable
}
