/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.common;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static java.util.stream.Collectors.joining;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class WordUseToolTest {
    @ParameterizedTest(name = "{0} in {1} gives {2}")
    @CsvSource(delimiter = '|', textBlock = """
    and    | ''                                    | ''
    and    | and                                   | [and]
    and    | And then there were none.             | [And][ then there were none.]
    and    | Chalk and cheese.                     | [Chalk ][and][ cheese.]
    and    | Try ending with and                   | [Try ending with ][and]
    and    | Andian                                | [Andian]
    and    | Sand                                  | [Sand]
    and    | Sandy                                 | [Sandy]
    and    | And then the sandy and andian and and | [And][ then the sandy ][and][ andian ][and][ ][and]
    don't  | Don't say don                         | [Don't][ say don]
    a.b    | axb a.b                               | [axb ][a.b]
    élan   | Élan and élan                         | [Élan][ and ][élan]
    and    | The ﬁnal cut and more                 | [The ﬁnal cut ][and][ more]
    und    | Straße und                            | [Straße ][und]
    und    | Große Straße, heiße Füße und          | [Große Straße, heiße Füße ][und]
    straße | Die STRAẞE                            | [Die ][STRAẞE]
    """)
    public void testSplit(final String word, final String use, final String expected) {
        String actual = WordUseTool.split(word, use).stream()
            .map("[%s]"::formatted)
            .collect(joining());

        assertEquals(expected, actual);
    }
}
