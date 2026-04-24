package com.udacity.webcrawler.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.udacity.webcrawler.WordCounts;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WordCountsTest {
  @Test
  void sortsByCountThenWordAndLimitsSize() {
    Map<String, Integer> input = Map.of(
        "beta", 3,
        "alpha", 5,
        "gamma", 3,
        "delta", 2);

    Map<String, Integer> sorted = WordCounts.sort(input, 3);

    Map<String, Integer> expected = new LinkedHashMap<>();
    expected.put("alpha", 5);
    expected.put("beta", 3);
    expected.put("gamma", 3);

    assertEquals(expected, sorted);
  }
}
