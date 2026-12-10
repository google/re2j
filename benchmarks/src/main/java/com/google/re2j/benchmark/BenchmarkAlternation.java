/*
 * Copyright (c) 2026 The Go Authors. All rights reserved.
 *
 * Use of this source code is governed by a BSD-style
 * license that can be found in the LICENSE file.
 */
package com.google.re2j.benchmark;

import com.google.re2j.Matcher;
import com.google.re2j.Pattern;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;

/**
 * Benchmarks alternation, optional-chain, word-boundary, and capture patterns that heavily exercise
 * {@code Machine.add}.
 */
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
public class BenchmarkAlternation {

  public enum Case {
    ALT12_NONCAP(
        "(?:foo|bar|baz|qux|quux|corge|grault|garply|waldo|fred|plugh|xyzzy)",
        "the quick brown fox jumps over the lazy dog and then finds xyzzy near the end of the line",
        /* expectedMatch= */ true,
        /* captureGroup= */ false),
    URL_CAP3_WB(
        "\\b(?:https?|ftp)://([a-zA-Z0-9.-]+)(?::(\\d+))?(/[^\\s]*)?\\b",
        "visit https://sub.example.com:8443/path/to/resource?x=1 or"
            + " ftp://files.example.org/pub/readme.txt today",
        /* expectedMatch= */ true,
        /* captureGroup= */ true),
    OPT_CHAIN_ALT(
        "^(?:(?:a?b?c?d?e?f?)|(?:g?h?i?j?k?l?)|(?:m?n?o?p?q?r?))\\w+$",
        "mnopqrs_identifier_12345",
        /* expectedMatch= */ true,
        /* captureGroup= */ false),
    CITATION_CAP(
        "\\[(\\d+(?:,\\s*\\d+)*)\\]",
        "according to studies [1, 2, 14] and reports [7] the result holds across trials"
            + " [100, 200, 300]",
        /* expectedMatch= */ true,
        /* captureGroup= */ true),
    ALT10_CAP1(
        "(?:alpha|beta|gamma|delta|epsilon|zeta|eta|theta|iota|kappa)\\s+(\\w+)",
        "measuring lambda mu nu xi omicron pi rho sigma tau kappa value123 done",
        /* expectedMatch= */ true,
        /* captureGroup= */ true),
    ALT16_PLUS_MISS(
        "(a|b|c|d|e|f|g|h|i|j|k|l|m|n|o|p)+z",
        "ababcbdbebfbgbhbibjbkblbmbnbobpababcbdbebfbgbhbibjbkblbmbnbobpx",
        /* expectedMatch= */ false,
        /* captureGroup= */ false);

    final String regex;
    final String input;
    final boolean expectedMatch;
    final boolean captureGroup;

    Case(String regex, String input, boolean expectedMatch, boolean captureGroup) {
      this.regex = regex;
      this.input = input;
      this.expectedMatch = expectedMatch;
      this.captureGroup = captureGroup;
    }
  }

  @Param({
    "ALT12_NONCAP",
    "URL_CAP3_WB",
    "OPT_CHAIN_ALT",
    "CITATION_CAP",
    "ALT10_CAP1",
    "ALT16_PLUS_MISS",
  })
  private Case testCase;

  private Pattern pattern;

  @Setup
  public void setup() {
    pattern = Pattern.compile(testCase.regex);
  }

  @Benchmark
  public void find(Blackhole bh) {
    Matcher matcher = pattern.matcher(testCase.input);
    boolean found = matcher.find();
    if (found != testCase.expectedMatch) {
      throw new AssertionError("Unexpected match result for " + testCase + ": " + found);
    }
    bh.consume(found);
    if (found && testCase.captureGroup) {
      bh.consume(matcher.end(1));
    }
  }
}
