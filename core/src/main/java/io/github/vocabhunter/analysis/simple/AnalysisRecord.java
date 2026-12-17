/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.simple;

import io.github.vocabhunter.analysis.core.CoreTool;

public record AnalysisRecord(
    String identifier,
    Integer line
) {
    public String normalised() {
        return CoreTool.toLowerCase(identifier);
    }
}
