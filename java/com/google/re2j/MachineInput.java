/*
 * Copyright (c) 2020 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
// Original Go source here:
// http://code.google.com/p/go/source/browse/src/pkg/regexp/regexp.go

package com.google.re2j;

/**
 * MachineInput abstracts different representations of the input text supplied to the Machine. It
 * provides one-character lookahead.
 */
abstract class MachineInput {

  private static final int UTF8_RUNE_ERROR = (0xFFFD << 3) | 1;

  static final int EOF = (-1 << 3);

  static MachineInput fromUTF8(byte[] b) {
    return new UTF8Input(b);
  }

  static MachineInput fromUTF8(byte[] b, int start, int end) {
    return new UTF8Input(b, start, end);
  }

  static MachineInput fromUTF16(CharSequence s) {
    return new UTF16Input(s, 0, s.length());
  }

  static MachineInput fromUTF16(CharSequence s, int start, int end) {
    return new UTF16Input(s, start, end);
  }

  //// Interface

  // Returns the rune at the specified index; the units are
  // unspecified, but could be UTF-8 byte, UTF-16 char, or rune
  // indices.  Returns the width (in the same units) of the rune in
  // the lower 3 bits, and the rune (Unicode code point) in the high
  // bits.  Never negative, except for EOF which is represented as -1
  // << 3 | 0.
  abstract int step(int pos);

  // can we look ahead without losing info?
  abstract boolean canCheckPrefix();

  // Returns the index relative to |pos| at which |re2.prefix| is found
  // in this input stream, or a negative value if not found.
  abstract int index(RE2 re2, int pos);

  // Returns a bitmask of EMPTY_* flags.
  abstract int context(int pos);

  // Returns the end position in the same units as step().
  abstract int endPos();

  // Decodes the UTF-8 rune starting at b[i] (bounded by end) per RFC 3629, matching Go's
  // utf8.DecodeRune. Returns EOF if i >= end, or (rune << 3) | width otherwise. Invalid or
  // truncated sequences (stray continuation bytes, overlong encodings, UTF-16 surrogates, and
  // values above U+10FFFF) decode to U+FFFD with width 1.
  static int utf8Step(byte[] b, int i, int end) {
    if (i >= end) {
      return EOF;
    }

    // UTF-8.  RFC 3629 in five lines:
    //
    // Unicode code points            UTF-8 encoding (binary)
    //         00-7F  (7 bits)   0tuvwxyz
    //     0080-07FF (11 bits)   110pqrst 10uvwxyz
    //     0800-FFFF (16 bits)   1110jklm 10npqrst 10uvwxyz
    // 010000-10FFFF (21 bits)   11110efg 10hijklm 10npqrst 10uvwxyz
    int b0 = b[i] & 0xFF; // zero extend
    if (b0 < 0x80) {
      return (b0 << 3) | 1;
    }
    int len;
    int mask;
    int min;
    if (b0 < 0xC2) { // 0x80-0xBF stray continuation, 0xC0-0xC1 overlong 2-byte
      return UTF8_RUNE_ERROR;
    } else if (b0 < 0xE0) { // 110xxxxx
      len = 2;
      mask = 0x1F;
      min = 0x80;
    } else if (b0 < 0xF0) { // 1110xxxx
      len = 3;
      mask = 0x0F;
      min = 0x800;
    } else if (b0 < 0xF5) { // 11110xxx
      len = 4;
      mask = 0x07;
      min = 0x10000;
    } else {
      return UTF8_RUNE_ERROR;
    }
    if (end - i < len) {
      return UTF8_RUNE_ERROR;
    }
    int r = b0 & mask;
    for (int k = 1; k < len; k++) {
      int bk = b[i + k];
      if ((bk & 0xC0) != 0x80) {
        return UTF8_RUNE_ERROR;
      }
      r = (r << 6) | (bk & 0x3F);
    }
    if (r < min || r > 0x10FFFF || (r >= 0xD800 && r <= 0xDFFF)) {
      return UTF8_RUNE_ERROR;
    }
    return (r << 3) | len;
  }

  //// Implementations

  // An implementation of MachineInput for UTF-8 byte arrays.
  // |pos| and |width| are byte indices.
  private static class UTF8Input extends MachineInput {

    final byte[] b;
    final int start;
    final int end;

    UTF8Input(byte[] b) {
      this.b = b;
      start = 0;
      end = b.length;
    }

    UTF8Input(byte[] b, int start, int end) {
      if (end > b.length) {
        throw new ArrayIndexOutOfBoundsException(
            "end is greater than length: " + end + " > " + b.length);
      }
      this.b = b;
      this.start = start;
      this.end = end;
    }

    @Override
    int step(int i) {
      return utf8Step(b, i + start, end);
    }

    @Override
    boolean canCheckPrefix() {
      return true;
    }

    @Override
    int index(RE2 re2, int pos) {
      if (re2.prefixUTF8.length == 0) {
        return 0;
      }
      pos += start;
      int i = Utils.indexOf(b, re2.prefixUTF8, pos);
      return i < 0 ? i : i - pos;
    }

    @Override
    int context(int pos) {
      pos += this.start;
      int r1 = -1;
      if (pos > this.start && pos <= this.end) {
        int start = pos - 1;
        r1 = b[start--] & 0xFF; // convert to unsigned byte
        if (r1 >= 0x80) { // decode UTF-8
          // Find start, up to 4 bytes earlier.
          int lim = pos - 4;
          if (lim < this.start) {
            lim = this.start;
          }
          while (start >= lim && (b[start] & 0xC0) == 0x80) { // 10xxxxxx
            start--;
          }
          if (start < this.start) {
            start = this.start;
          }
          int r = step(start - this.start);
          r1 = (start + (r & 7) == pos) ? (r >> 3) : 0xFFFD;
        }
      }
      int r2 = pos < this.end ? (step(pos - this.start) >> 3) : -1;
      return Utils.emptyOpContext(r1, r2);
    }

    @Override
    int endPos() {
      return end;
    }
  }

  // |pos| and |width| are in Java "char" units.
  private static class UTF16Input extends MachineInput {
    final CharSequence str;
    final int start;
    final int end;

    public UTF16Input(CharSequence str, int start, int end) {
      this.str = str;
      this.start = start;
      this.end = end;
    }

    @Override
    int step(int pos) {
      pos += start;
      if (pos < end) {
        int rune = Character.codePointAt(str, pos);
        return rune << 3 | Character.charCount(rune);
      } else {
        return EOF;
      }
    }

    @Override
    boolean canCheckPrefix() {
      return true;
    }

    @Override
    int index(RE2 re2, int pos) {
      pos += start;
      // A raw indexOf hit can land on the low half of a well-formed surrogate
      // pair (only when the needle starts with a low-surrogate unit).  Such a
      // position is not a codepoint boundary: step() would decode the lone
      // low unit as a rune and a lone-low pattern could match into the pair
      // interior, inconsistently with range classes (which have no literal
      // prefix and therefore never reach interior positions).  Skip interior
      // hits and keep searching -- but honor the explicitly given search
      // start as-is: Matcher.find(int) handed a pair-interior position
      // matches AT it (java.util.regex parity), so only hits strictly beyond
      // the start are scan hits subject to the boundary rule.
      int i = indexOf(str, re2.prefix, pos);
      while (i >= 0 && i > pos && isPairInterior(i)) {
        i = indexOf(str, re2.prefix, i + 1);
      }
      return i < 0 ? i : i - pos;
    }

    private boolean isPairInterior(int i) {
      return i > start
          && Character.isLowSurrogate(str.charAt(i))
          && Character.isHighSurrogate(str.charAt(i - 1));
    }

    @Override
    int context(int pos) {
      pos += start;
      int r1 = pos > 0 && pos <= str.length() ? Character.codePointBefore(str, pos) : -1;
      int r2 = pos < str.length() ? Character.codePointAt(str, pos) : -1;
      return Utils.emptyOpContext(r1, r2);
    }

    @Override
    int endPos() {
      return end;
    }

    private int indexOf(CharSequence hayStack, String needle, int pos) {
      if (hayStack instanceof String) {
        return ((String) hayStack).indexOf(needle, pos);
      }
      if (hayStack instanceof StringBuilder) {
        return ((StringBuilder) hayStack).indexOf(needle, pos);
      }
      return indexOfFallback(hayStack, needle, pos);
    }

    // Modified version of {@link String#indexOf(String) that allows a CharSequence.
    private int indexOfFallback(CharSequence hayStack, String needle, int fromIndex) {
      if (fromIndex >= hayStack.length()) {
        return needle.isEmpty() ? 0 : -1;
      }
      if (fromIndex < 0) {
        fromIndex = 0;
      }
      if (needle.isEmpty()) {
        return fromIndex;
      }

      char first = needle.charAt(0);
      int max = hayStack.length() - needle.length();

      for (int i = fromIndex; i <= max; i++) {
        /* Look for first character. */
        if (hayStack.charAt(i) != first) {
          while (++i <= max && hayStack.charAt(i) != first) {}
        }

        /* Found first character, now look at the rest of v2 */
        if (i <= max) {
          int j = i + 1;
          int end = j + needle.length() - 1;
          for (int k = 1; j < end && hayStack.charAt(j) == needle.charAt(k); j++, k++) {}

          if (j == end) {
            /* Found whole string. */
            return i;
          }
        }
      }
      return -1;
    }
  }
}
