/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.grid;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TextGridManagerFilterTest {
    @ParameterizedTest(name = "{0} is rejected: {1}")
    @CsvSource(delimiter = '|', textBlock = """
    ''        | false
    ' '       | false
    Hello     | false
    Don't     | false
    Two Words | true
    """)
    public void testFilter(final String text, final boolean expected) {
        assertEquals(expected, TextGridManagerImpl.FILTER.test(text));
    }
}
