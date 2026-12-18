/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.model;

import io.github.vocabhunter.analysis.marked.MarkedWord;
import io.github.vocabhunter.analysis.marked.WordState;

public record FilterSessionWord(
    String wordIdentifier,
    WordState state
) {
    public FilterSessionWord(final MarkedWord word) {
        this(word.wordIdentifier(), word.state());
    }
}
