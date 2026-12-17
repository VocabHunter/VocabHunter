/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.grid;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public record TextGrid(
    List<GridLine> lines,
    List<GridColumn> columns
) {
    public TextGrid {
        lines = List.copyOf(lines);
        columns = List.copyOf(columns);
    }

    @Override
    public String toString() {
        String header = IntStream.range(0, columns.size())
            .mapToObj(i -> toString(i, columns.get(i)))
            .collect(Collectors.joining(","));
        String textBody = lines.stream()
            .map(GridLine::toString)
            .collect(Collectors.joining("\n"));

        return header + ":\n" + textBody;
    }

    private String toString(final int index, final GridColumn column) {
        return "Column %s (%s accepted)".formatted(index + 1, column.acceptedCount());
    }
}
