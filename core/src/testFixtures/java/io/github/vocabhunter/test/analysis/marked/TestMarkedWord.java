/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.test.analysis.marked;

import io.github.vocabhunter.analysis.marked.MarkedWord;
import io.github.vocabhunter.analysis.marked.WordState;

public record TestMarkedWord(
    String wordIdentifier,
    int useCount,
    WordState state
) implements MarkedWord {
    // No further record configuration required
}
