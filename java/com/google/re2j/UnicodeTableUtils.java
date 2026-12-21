/*
 * Copyright (c) 2026 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
package com.google.re2j;

import java.util.Arrays;
import java.util.concurrent.ConcurrentMap;

/** Stateless runtime helpers for decoding, looking up, and merging {@link UnicodeTables} data. */
final class UnicodeTableUtils {

  // Little-endian base-45 VLQ over printable ASCII [32, 126] excluding '"', '\'', '<', '>', '\\'
  // (90 chars total). Digit values [0, 44] emit d and continue; [45, 89] emit (d - 45) and
  // terminate the integer.
  private static final int VLQ_BASE = 45;
  private static final int VLQ_ASCII_START = 32;

  private static int decodeDigit(char c) {
    int d = c - VLQ_ASCII_START;
    if (c > '\\') {
      return d - 5;
    } else if (c > '>') {
      return d - 4;
    } else if (c > '<') {
      return d - 3;
    } else if (c > '\'') {
      return d - 2;
    } else if (c > '"') {
      return d - 1;
    }
    return d;
  }



  private UnicodeTableUtils() {}

  /**
   * Returns the cached table for {@code name}, decoding and caching it from {@code data} if absent,
   * or {@code null} if {@code name} is not in {@code index}.
   *
   * <p>Unlike {@link ConcurrentMap#computeIfAbsent}, this performs a lock-free {@link
   * ConcurrentMap#get} first (avoiding synchronization on hash-bucket collisions), avoids locking
   * or allocating a {@code ReservationNode} on misses, and avoids recursive-update hazards when
   * {@link #mergeAndCache} resolves leaf categories.
   */
  static int[] lookup(ConcurrentMap<String, int[]> map, String data, String index, String name) {
    int[] table = map.get(name);
    if (table != null) {
      return table;
    }
    int offset = findOffset(index, name);
    if (offset < 0) {
      return null;
    }
    return cache(map, name, decodeRanges(data, offset));
  }

  /**
   * Merges pairwise-disjoint 2-letter leaf categories concatenated in {@code subcats} into a
   * sorted, disjoint range table and caches it in {@code map} under {@code name}.
   *
   * <p>Called by {@link UnicodeTables#category} on a cache miss for one of the single-letter
   * container categories ({@code C}, {@code L}, {@code M}, {@code N}, {@code P}, {@code S}, {@code
   * Z}), which are omitted from the packed {@code data} string to avoid duplicating their leaf
   * categories. Each referenced leaf category is also decoded and cached in {@code map} via {@link
   * #lookup}, and subsequent lookups for {@code name} hit {@code map} directly.
   */
  static int[] mergeAndCache(
      ConcurrentMap<String, int[]> map, String data, String index, String name, String subcats) {
    return cache(map, name, merge(map, data, index, subcats));
  }

  /**
   * Decodes {@code count} delta-encoded {@code (lo, hi, delta)} case-fold triples with
   * zigzag-encoded signed {@code delta}.
   */
  static int[] decodeFoldRanges(String data) {
    int[] pos = {0};
    int count = decodeVlq(data, pos);
    int[] out = new int[count * 3];
    int prev = -1;
    for (int i = 0; i < count * 3; i += 3) {
      int lo = prev + 1 + decodeVlq(data, pos);
      int hi = lo + decodeVlq(data, pos);
      int zz = decodeVlq(data, pos);
      out[i] = lo;
      out[i + 1] = hi;
      // Zigzag decode (0 -> 0, 1 -> -1, 2 -> 1, 3 -> -2, ...). VLQ only encodes non-negative ints
      // compactly, while fold deltas are often small negative numbers (e.g. -32 for 'a' -> 'A');
      // zigzag maps small signed values near zero to small non-negative ones instead of huge
      // unsigned two's-complement ints. Here -(zz & 1) is 0 for even zz (yielding zz / 2) and -1
      // (all 1-bits) for odd zz (yielding ~(zz >>> 1) == -(zz + 1) / 2).
      out[i + 2] = (zz >>> 1) ^ -(zz & 1);
      prev = hi;
    }
    return out;
  }

  private static int[] cache(ConcurrentMap<String, int[]> map, String name, int[] table) {
    int[] existing = map.putIfAbsent(name, table);
    return existing != null ? existing : table;
  }

  // Returns the offset for name in index, or -1 if absent. Requires index to have a leading space
  // and every entry in the form "<name>:<offset> " with a trailing space.
  private static int findOffset(String index, String name) {
    // name comes straight from user-supplied regexes inside \p{...}, so reject delimiters;
    // otherwise an input like \p{Cc:0 Cf} could match across adjacent entries.
    if (name.indexOf(' ') >= 0 || name.indexOf(':') >= 0) {
      return -1;
    }
    int pos = index.indexOf(' ' + name + ':');
    if (pos < 0) {
      return -1;
    }
    int start = pos + name.length() + 2;
    return Integer.parseInt(index.substring(start, index.indexOf(' ', start)));
  }

  // Decodes a VLQ count followed by that many delta-encoded (lo, hi, stride) triples starting at
  // offset, where gap = lo - (prev + 1) and prev is the previous triple's hi (initially -1).
  // Triples with stride == 1 and stride != 1 are encoded differently, distinguished by bit 0 of the
  // first VLQ:
  //   - stride == 1: two VLQs: gap << 1, and hi - lo.
  //   - stride != 1: three VLQs: (gap << 1) | 1, (hi - lo) / stride, and stride - 2.
  private static int[] decodeRanges(String data, int offset) {
    int[] pos = {offset};
    int count = decodeVlq(data, pos);
    int[] out = new int[count * 3];
    int prev = -1;
    for (int i = 0; i < count * 3; i += 3) {
      int tag = decodeVlq(data, pos);
      int lo = prev + 1 + (tag >>> 1);
      int span = decodeVlq(data, pos);
      int stride = (tag & 1) == 0 ? 1 : decodeVlq(data, pos) + 2;
      int hi = lo + span * stride;
      out[i] = lo;
      out[i + 1] = hi;
      out[i + 2] = stride;
      prev = hi;
    }
    return out;
  }

  // Returns a decoded non-negative VLQ integer. `pos` is a single-element array that is the mutable
  // position in `data`.
  private static int decodeVlq(String data, int[] pos) {
    int result = 0;
    int mult = 1;
    int i = pos[0];
    while (true) {
      int d = decodeDigit(data.charAt(i++));
      if (d >= VLQ_BASE) {
        pos[0] = i;
        return result + (d - VLQ_BASE) * mult;
      }
      result += d * mult;
      mult *= VLQ_BASE;
    }
  }

  /**
   * Synthesizes a single-letter container category (omitted from {@code data} to avoid duplicating
   * its leaves) from its 2-letter leaf categories concatenated in {@code subcats}. For example,
   * resolving {@code \p{L}} passes {@code subcats = "LlLmLoLtLu"} to merge {@code Ll}, {@code Lm},
   * {@code Lo}, {@code Lt}, and {@code Lu} into one sorted {@code (lo, hi, stride)} table.
   *
   * <p>Performs a k-way merge of the pairwise-disjoint leaves, consuming the remainder of an input
   * triple at once whenever it has at least 3 codepoints left and no other leaf falls inside it.
   *
   * @param map cache of decoded category tables, keyed by category name; each referenced leaf is
   *     looked up (and cached on a miss) here via {@link #lookup}
   * @param data packed base-45 VLQ string containing the encoded range tables
   * @param index space-delimited {@code <name>:<offset>} index mapping leaf category names to
   *     offsets in {@code data}
   * @param subcats concatenation of the pairwise-disjoint 2-letter leaf category names to merge
   */
  private static int[] merge(
      ConcurrentMap<String, int[]> map, String data, String index, String subcats) {
    int nsubcats = subcats.length() / 2;
    int[][] parts = new int[nsubcats][];
    int[] cur = new int[nsubcats];
    int[] idx = new int[nsubcats];
    // For the i'th leaf category: parts[i] is its (lo, hi, stride) table, cur[i] is its next
    // unconsumed codepoint, and idx[i] is the index in parts[i] of the next triple to consume.
    for (int i = 0; i < nsubcats; i++) {
      int[] p = lookup(map, data, index, subcats.substring(i * 2, i * 2 + 2));
      parts[i] = p;
      cur[i] = p.length > 0 ? p[0] : Integer.MAX_VALUE;
    }
    int[] buf = new int[64 * 3];
    int outLen = 0;
    int runStart = -1;
    int runLast = -1;
    int runStride = -1;
    // Each iteration of this loop picks the leaf with the smallest unconsumed codepoint, folds
    // either that single codepoint or the rest of its current triple into the in-progress output
    // run (flushing the run to buf whenever it can no longer be extended), and advances that leaf.
    // runStart == -1 means no run is open; runStride == -1 means the open run has one codepoint.
    while (true) {
      int min = Integer.MAX_VALUE;
      int minIdx = -1;
      int second = Integer.MAX_VALUE;
      // Set min to the smallest codepoint in cur, minIdx to its index, and second to the next
      // smallest codepoint.
      for (int i = 0; i < nsubcats; i++) {
        int v = cur[i];
        if (v < min) {
          second = min;
          min = v;
          minIdx = i;
        } else if (v < second) {
          second = v;
        }
      }
      if (minIdx < 0) {
        break;
      }
      // Consume the min triple into the current output run.
      int[] p = parts[minIdx];
      int pi = idx[minIdx];
      int hi = p[pi + 1];
      int stride = p[pi + 2];
      // Consume the rest of this triple at once if no other leaf falls inside it and at least 3
      // codepoints remain (a 2-codepoint triple is just a pair that may re-pair more compactly
      // with neighboring leaves when consumed individually).
      int end = hi < second && hi - min > stride ? hi : min;
      // step == -1 means a single codepoint whose stride is not yet fixed.
      int step = end > min ? stride : -1;
      int gap = min - runLast;
      if (runStart == -1) {
        runStart = min;
        runStride = step;
      } else if ((runStride == -1 || runStride == gap) && (step == -1 || step == gap)) {
        runStride = gap;
      } else {
        buf = appendTriple(buf, outLen, runStart, runLast, runStride);
        outLen += 3;
        runStart = min;
        runStride = step;
      }
      runLast = end;
      if (end == hi) {
        pi += 3;
        idx[minIdx] = pi;
        cur[minIdx] = pi < p.length ? p[pi] : Integer.MAX_VALUE;
      } else {
        cur[minIdx] = end + stride;
      }
    }
    if (runStart != -1) {
      buf = appendTriple(buf, outLen, runStart, runLast, runStride);
      outLen += 3;
    }
    return Arrays.copyOf(buf, outLen);
  }

  private static int[] appendTriple(int[] buf, int outLen, int lo, int hi, int stride) {
    if (outLen + 3 > buf.length) {
      buf = Arrays.copyOf(buf, buf.length * 2);
    }
    buf[outLen] = lo;
    buf[outLen + 1] = hi;
    buf[outLen + 2] = stride == -1 ? 1 : stride;
    return buf;
  }
}
