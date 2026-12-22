/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.simple;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.Stream;

import static java.util.function.Predicate.not;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class WordStreamToolTest {
    @ParameterizedTest(name = "{0} gives {1}")
    @CsvSource(delimiter = '|', textBlock = """
    ''                     | ''
    ''''                   | ''
    .                      | ''
    a                      | a
    This is a test.        | This is a test
    ' This  is  a  test. ' | This is a test
    "This is a test."      | This is a test
    '''This is a test.'''  | This is a test
    This "is a" test.      | This is a test
    This 'is a' test.      | This is a test
    This, 'is a' test.     | This is a test
    This--is a--test.      | This is a test
    Don't                  | Don't
    Don't wait             | Don't wait
    Wait don't             | Wait don't
    I don't wait           | I don't wait
    I 'don't' wait         | I don't wait
    I "don't" wait         | I don't wait
    """)
    public void testWords(final String line, final String words) {
        List<String> expected = Stream.of(words.split(" "))
            .filter(not(String::isEmpty))
            .toList();
        List<String> actual = WordStreamTool.words(line)
            .toList();

        assertEquals(expected, actual);
    }
}
