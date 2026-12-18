/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.settings;

import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public record ExcelListedFile(
    Path file,
    Set<Integer> columns
) implements ListedFile {
    public ExcelListedFile {
        columns = Collections.unmodifiableSortedSet(new TreeSet<>(columns));
    }
}
