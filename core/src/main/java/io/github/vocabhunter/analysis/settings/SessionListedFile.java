/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.settings;

import java.nio.file.Path;

public record SessionListedFile(
    Path file,
    boolean includeUnknown
) implements ListedFile {
    // No further record configuration required
}
