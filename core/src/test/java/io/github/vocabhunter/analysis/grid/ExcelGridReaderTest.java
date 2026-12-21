/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.grid;

import io.github.vocabhunter.test.analysis.grid.GridTestTool;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.util.List;

import static io.github.vocabhunter.test.core.TestResourceTool.copyResource;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExcelGridReaderTest {
    private static final List<GridLine> EXPECTED = GridTestTool.normalisedGridLines();

    @TempDir
    private Path directory;

    private final GridReader target = new ExcelGridReaderImpl();

    @ParameterizedTest
    @CsvSource({
        "test.xls",
        "test.xlsx"
    })
    public void testReadGrid(final String name) throws Exception {
        Path file = copyResource(directory, name);

        List<GridLine> result = target.readGrid(file, "B1"::equals);

        assertEquals(EXPECTED, result, "Validate " + name);
    }
}
