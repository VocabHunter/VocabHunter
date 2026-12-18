/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.grid;

public record GridCell(
    String content,
    boolean rejected
) {
    public static final GridCell EMPTY_CELL = new GridCell("", false);

    public boolean isEmpty() {
        return content.isEmpty();
    }

    public boolean isIncluded() {
        return !(rejected || isEmpty());
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder(content);

        if (isEmpty()) {
            buffer.append("(empty)");
        }
        if (rejected) {
            buffer.append(" (rejected)");
        }

        return buffer.toString();
    }
}
