/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.session;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FileNameToolTest {
    @ParameterizedTest(name = "{0} becomes {1}")
    @CsvSource(delimiter = '|', textBlock = """
    ''                    | .wordy
    test.wordy            | test.wordy
    test                  | test.wordy
    /root/next/test.wordy | /root/next/test.wordy
    /root/next/test       | /root/next/test.wordy
    """)
    public void testEnsureSuffix(final String original, final String expected) {
        Path actual = FileNameTool.ensureSessionFileHasSuffix(Path.of(original));

        assertEquals(Path.of(expected), actual);
    }

    @ParameterizedTest(name = "{0} is a session file: {1}")
    @CsvSource(delimiter = '|', textBlock = """
    test.wordy       | true
    /home/test.wordy | true
    /home/test       | false
    /home/test.txt   | false
    """)
    public void testIsSessionFile(final String name, final boolean expected) {
        assertEquals(expected, FileNameTool.isSessionFile(Path.of(name)));
    }
}
