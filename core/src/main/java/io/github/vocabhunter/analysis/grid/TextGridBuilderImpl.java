/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.grid;

import io.github.vocabhunter.analysis.core.CoreTool;

import java.util.List;
import java.util.stream.IntStream;

public class TextGridBuilderImpl implements TextGridBuilder {
    @Override
    public TextGrid build(final List<GridLine> lines) {
        List<GridLine> normalised = normalise(lines);

        return new TextGrid(normalised, columns(normalised));
    }

    private List<GridLine> normalise(final List<GridLine> lines) {
        List<GridLine> normalised = lines.stream()
            .map(this::normalise)
            .toList();
        int last = CoreTool.findLast(normalised, l -> !l.cells().isEmpty())
            .orElse(-1) + 1;

        return normalised.subList(0, last);
    }

    private GridLine normalise(final GridLine input) {
        List<GridCell> cells = input.cells();
        int fullCount = cells.size();
        int newCount = CoreTool.findLast(cells, c -> !c.isEmpty())
            .orElse(-1) + 1;

        if (fullCount == newCount) {
            return input;
        } else {
            return new GridLine(cells.subList(0, newCount));
        }
    }

    private List<GridColumn> columns(final List<GridLine> lines) {
        int width = lines.stream()
            .mapToInt(l -> l.cells().size())
            .max()
            .orElse(0);

        return IntStream.range(0, width)
            .mapToObj(i -> new GridColumn(includedCount(lines, i)))
            .toList();
    }

    private int includedCount(final List<GridLine> lines, final int column) {
        long count = lines.stream()
            .map(GridLine::cells)
            .filter(cells -> column < cells.size() && cells.get(column).isIncluded())
            .count();

        return Math.toIntExact(count);
    }
}
