/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.search;

import io.github.vocabhunter.gui.common.SequencedWord;
import io.github.vocabhunter.gui.common.TestSequencedWord;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MatchMakerTest {
    @ParameterizedTest(name = "{0} matches {1}: {2}")
    @CsvSource(delimiter = '|', textBlock = """
    ''      | Word | true
    and     | ''   | false
    ''      | ''   | true
    x       | Word | false
    or      | Word | true
    Word    | Word | true
    \u00F3r | Word | true
    WORD    | Word | true
    ' or '  | Word | true
    """)
    public void testMatch(final String search, final String word, final boolean expected) {
        Predicate<SequencedWord> target = SearchTool.matchMaker(search);

        assertEquals(expected, target.test(new TestSequencedWord(word)));
    }
}
