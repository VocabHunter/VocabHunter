/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.common;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static java.util.function.Predicate.not;

public final class WordUseTool {
    private static final String WHOLE_WORD = "(?<!\\p{javaLetter})%s(?!\\p{javaLetter})";

    private WordUseTool() {
        // Prevent instantiation - all methods are static
    }

    public static List<String> split(final String word, final String use) {
        String regex = WHOLE_WORD.formatted(Pattern.quote(word));
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

        return Stream.of(pattern.splitWithDelimiters(use, 0))
            .filter(not(String::isEmpty))
            .toList();
    }
}
