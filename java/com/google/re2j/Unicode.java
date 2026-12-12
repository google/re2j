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
  static final int MIN_FOLD = UnicodeTables.CaseOrbit.MIN_FOLD;
  static final int MAX_FOLD = UnicodeTables.CaseOrbit.MAX_FOLD;

  // Binary-searches a flat array of sorted, disjoint triples [lo, hi, payload, ...]
  // and returns the base index of the triple containing r, or -1 if none matches.
  private static int findRange(int[] ranges, int r) {
    for (int lo = 0, hi = ranges.length; lo < hi; ) {
      int d = hi - lo;
      // d is a multiple of 3: if d = 6k, d >>> 1 = 3k; if d = 6k + 3, (d >>> 1) - 1 = 3k.
      int m = lo + (d >>> 1) - (d & 1);
      if (r < ranges[m]) {
        hi = m;
      } else if (r > ranges[m + 1]) {
        lo = m + 3;
      } else {
        return m;
      }
    }
    return -1;
  }

  // is32 uses binary search to test whether rune is in the specified
  // flat array of 32-bit range triples [lo, hi, stride, ...].
  private static boolean is32(int[] ranges, int r) {
    int m = findRange(ranges, r);
    return m >= 0 && ((r - ranges[m]) % ranges[m + 2]) == 0;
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
    return is(UnicodeTables.category("Lu"), r);
  }

  // isPrint reports whether the rune is printable (Unicode L/M/N/P/S or ' ').
  static boolean isPrint(int r) {
    if (r <= MAX_LATIN1) {
      return (r >= 0x20 && r < 0x7F) || (r >= 0xA1 && r != 0xAD);
    }
    return is(UnicodeTables.category("L"), r)
        || is(UnicodeTables.category("M"), r)
        || is(UnicodeTables.category("N"), r)
        || is(UnicodeTables.category("P"), r)
        || is(UnicodeTables.category("S"), r);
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
    if (r < MIN_FOLD || r > MAX_FOLD) {
      return r;
    }
    int[] ranges = UnicodeTables.CaseOrbit.FOLD_RANGES;
    int m = findRange(ranges, r);
    if (m < 0) {
      return r;
    }
    // FOLD_RANGES triples are (lo, hi, delta): delta == 0 marks an even-length run of
    // adjacent swapping pairs (lo <-> lo+1, ...); delta != 0 marks simpleFold(r) == r + delta.
    int delta = ranges[m + 2];
    if (delta == 0) {
      return ((r - ranges[m]) & 1) == 0 ? r + 1 : r - 1;
    }
    return r + delta;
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
