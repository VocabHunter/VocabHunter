/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.core;

import java.util.function.IntPredicate;
import java.util.stream.IntStream;

public final class PreferredFormTool {
    private PreferredFormTool() {
        // Prevent instantiation - all methods are static
    }

    public static String preferredForm(final String s1, final String s2) {
        if (s1.equals(s2)) {
            return s1;
        } else {
            IntPredicate lowerInFirst = i -> Character.isLowerCase(s1.charAt(i));
            boolean isFirst = differences(s1, s2)
                .allMatch(lowerInFirst);
            boolean isSecond = differences(s1, s2)
                .noneMatch(lowerInFirst);

            return preferredForm(s1, s2, isFirst, isSecond);
        }
    }

    private static String preferredForm(final String s1, final String s2, final boolean isFirst, final boolean isSecond) {
        if (isFirst) {
            return s1;
        } else if (isSecond) {
            return s2;
        } else {
            return CoreTool.toLowerCase(s1);
        }
    }

    private static IntStream differences(final String s1, final String s2) {
        return IntStream.range(0, s1.length())
            .filter(i -> s1.charAt(i) != s2.charAt(i));
    }
}
