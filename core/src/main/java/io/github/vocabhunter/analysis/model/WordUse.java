/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.model;

import java.util.List;

public record WordUse(
    String wordIdentifier,
    int useCount,
    List<Integer> lineNos
) implements AnalysisWord {
    public WordUse {
        lineNos = lineNos.stream()
            .sorted()
            .distinct()
            .toList();
    }
}
