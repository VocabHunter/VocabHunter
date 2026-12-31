/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileToolTest {
    private static final String ERROR_TEMPLATE = "Error %s";

    @TempDir
    private Path directory;

    private Path existingFile;

    private Path newFile;

    private Path subDirectory;

    @BeforeEach
    public void setUp() throws Exception {
        existingFile = directory.resolve("existingFile");
        Files.createFile(existingFile);
        newFile = directory.resolve("newFile");
        subDirectory = directory.resolve("directory");
        Files.createDirectories(subDirectory);
    }

    @Test
    public void testEnsureDirectoryExists() {
        Path newDirectory = directory.resolve("parent").resolve("child");

        FileTool.ensureDirectoryExists(newDirectory.resolve("file"), ERROR_TEMPLATE);

        assertTrue(Files.isDirectory(newDirectory));
    }

    @Test
    public void testEnsureDirectoryExistsWithDirectory() {
        assertDoesNotThrow(() -> FileTool.ensureDirectoryExists(existingFile, ERROR_TEMPLATE));
    }

    @Test
    public void testEnsureDirectoryExistsWithError() {
        Path impossible = existingFile.resolve("file");

        assertThrows(VocabHunterException.class, () -> FileTool.ensureDirectoryExists(impossible, ERROR_TEMPLATE));
    }

    @Test
    public void testEnsureDirectoryExistsWithoutBase() {
        Path file = Path.of("file");

        assertDoesNotThrow(() -> FileTool.ensureDirectoryExists(file, ERROR_TEMPLATE));
    }

    @Test
    public void testWriteMinimalJsonSuccess() throws Exception {
        FileTool.writeMinimalJson(newFile, ERROR_TEMPLATE);

        List<String> result = Files.readAllLines(newFile);
        List<String> expected = List.of("{}");

        assertEquals(expected, result);
    }

    @Test
    public void testWriteMinimalJsonFailure() {
        assertThrows(VocabHunterException.class, () -> FileTool.writeMinimalJson(subDirectory, ERROR_TEMPLATE));
    }

    @Test
    public void testReadThenWriteJson() {
        FileToolTestBean bean = new FileToolTestBean("left", "right");

        FileTool.writeAsJson(newFile, bean, ERROR_TEMPLATE);
        FileToolTestBean result = FileTool.readFromJson(FileToolTestBean.class, newFile, ERROR_TEMPLATE);

        assertEquals(bean, result);
    }

    @Test
    public void testWriteAsJsonWithError() {
        assertThrows(VocabHunterException.class, () -> FileTool.writeAsJson(subDirectory, new FileToolTestBean(), ERROR_TEMPLATE));
    }

    @Test
    public void testReadFromJsonWithError() {
        assertThrows(VocabHunterException.class, () -> FileTool.readFromJson(FileToolTestBean.class, subDirectory, ERROR_TEMPLATE));
    }
}
