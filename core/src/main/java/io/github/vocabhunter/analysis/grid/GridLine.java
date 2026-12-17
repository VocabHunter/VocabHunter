/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.grid;

import java.util.List;

import static java.util.stream.Collectors.joining;

public record GridLine(
    List<GridCell> cells
) {
    public GridLine {
        cells = List.copyOf(cells);
    }

    public GridLine(final GridCell... cells) {
        this(List.of(cells));
    }

    public GridCell getCell(final int index) {
        if (index < cells.size()) {
            return cells.get(index);
        } else {
            return GridCell.EMPTY_CELL;
        }
    }

    @Override
    public String toString() {
        return cells.stream()
            .map(GridCell::toString)
            .collect(joining(","));
    }
}
