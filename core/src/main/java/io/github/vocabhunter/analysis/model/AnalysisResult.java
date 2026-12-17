/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.model;

import java.util.List;

public record AnalysisResult(
    String name,
    List<WordUse> orderedUses,
    List<String> lines
) {
    public AnalysisResult {
        orderedUses = List.copyOf(orderedUses);
        lines = List.copyOf(lines);
    }
}
