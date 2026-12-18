/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.model;

import io.github.vocabhunter.analysis.settings.ListedFile;

import java.util.List;

public record FilterSettings(
    int minimumLetters,
    int minimumOccurrences,
    boolean allowInitialCapitals,
    List<ListedFile> filterFiles
) {
    public FilterSettings {
        filterFiles = List.copyOf(filterFiles);
    }
}
