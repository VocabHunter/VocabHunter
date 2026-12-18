/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.common;

public record TestSequencedWord(
    String wordIdentifier,
    int sequenceNo
) implements SequencedWord {
    public TestSequencedWord(final String wordIdentifier) {
        this(wordIdentifier, -1);
    }
}
