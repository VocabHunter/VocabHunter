/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.settings;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static io.github.vocabhunter.analysis.settings.FileListManagerImpl.SETTINGS_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileListManagerTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String JSON_TEMPLATE = """
        {
          "formatVersion": 1,
          "filterFiles": [
            {
              "type": "SESSION",
              "file": "%s",
              "includeUnknown": true
            },
            {
              "type": "DOCUMENT",
              "file": "%s"
            },
            {
              "type": "EXCEL",
              "file": "%s",
              "columns": [1, 2, 3]
            }
          ]
        }
        """;

    @TempDir
    private Path directory;

    private Path settingsFile;

    private SessionListedFile file1;

    private DocumentListedFile file2;

    private ExcelListedFile file3;

    private FileListManager target;

    @BeforeEach
    public void setUp() {
        settingsFile = directory.resolve(SETTINGS_JSON);
        target = new FileListManagerImpl(settingsFile);

        Path path1 = directory.resolve("file1");
        file1 = new SessionListedFile(path1, true);

        Path path2 = directory.resolve("file2");
        file2 = new DocumentListedFile(path2);

        Path path3 = directory.resolve("file3");
        file3 = new ExcelListedFile(path3, Set.of(3, 1, 2));
    }

    @Test
    public void testEmpty() {
        List<ListedFile> actual = target.getFilterFiles();

        assertTrue(actual.isEmpty(), "Empty file list");
    }

    @Test
    public void testAdd() {
        List<ListedFile> expected = List.of(file1, file2, file3);

        target.setFilterFiles(expected);

        List<ListedFile> actual = target.getFilterFiles();

        assertEquals(expected, actual, "Files");
    }

    @Test
    @SuppressFBWarnings("VA_FORMAT_STRING_USES_NEWLINE")
    public void testSavedFormat() throws Exception {
        String json = JSON_TEMPLATE.formatted(file1.file().toUri(), file2.file().toUri(), file3.file().toUri());
        JsonNode expected = MAPPER.readTree(json);

        target.setFilterFiles(List.of(file1, file2, file3));

        JsonNode actual = MAPPER.readTree(settingsFile.toFile());

        assertEquals(expected, actual, "Saved format");
    }
}
