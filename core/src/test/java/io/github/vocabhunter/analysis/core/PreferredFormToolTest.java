/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.core;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.github.vocabhunter.analysis.core.PreferredFormTool.preferredForm;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PreferredFormToolTest {
    @ParameterizedTest(name = "{0} and {1} give {2}")
    @CsvSource(delimiter = '|', textBlock = """
    Word | Word | Word
    word | word | word
    WORD | WORD | WORD
    Word | WORD | Word
    WORD | Word | Word
    word | Word | word
    Word | word | word
    wORd | WorD | word
    """)
    public void testPreferredForm(final String word1, final String word2, final String expected) {
        assertEquals(expected, preferredForm(word1, word2));
    }
}
