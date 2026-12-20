/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.session;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.vocabhunter.analysis.core.VocabHunterException;
import io.github.vocabhunter.analysis.marked.WordState;
import io.github.vocabhunter.test.core.TestFileManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SessionSerialiserTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String STATE_1_JSON = """
        {
          "formatVersion": 5,
          "name": "State 1",
          "orderedUses": [
            {
              "wordIdentifier": "Word1",
              "lineNos": [0, 1],
              "useCount": 3,
              "state": "KNOWN",
              "note": "My Note"
            },
            {
              "wordIdentifier": "Word2",
              "lineNos": [2, 3],
              "useCount": 2,
              "state": "UNSEEN"
            }
          ],
          "lines": ["Use 1", "Use 2", "Use 3", "Use 4"]
        }
        """;

    private TestFileManager files;

    private Path file;

    private final SessionState state1 = state("State 1");

    private final SessionState state2 = state("State 2");

    @BeforeEach
    public void setUp() throws Exception {
        files = new TestFileManager(getClass());
        file = files.addFile("file.json");
    }

    @AfterEach
    public void tearDown() throws Exception {
        files.cleanup();
    }

    @Test
    public void testNonexistentFile() {
        Path missingFile = Path.of("does-not-exist.json");

        assertThrows(VocabHunterException.class, () -> SessionSerialiser.read(missingFile));
    }

    @Test
    public void testEmptyFile() throws Exception {
        Files.createFile(file);

        assertThrows(VocabHunterException.class, () -> SessionSerialiser.read(file));
    }

    @Test
    public void testInvalidFile() throws Exception {
        Files.write(file, List.of("unreadable"));

        assertThrows(VocabHunterException.class, () -> SessionSerialiser.read(file));
    }

    @Test
    public void testSameState() {
        SessionState read = writeAndReadBackState1();

        assertEquals(state1, read, "Same state");
    }

    @Test
    public void testDifferentState() {
        SessionState read = writeAndReadBackState1();

        assertNotEquals(state2, read, "Different state");
    }

    @Test
    public void testSavedFormat() throws Exception {
        JsonNode expected = MAPPER.readTree(STATE_1_JSON);

        SessionSerialiser.write(file, state1);

        JsonNode actual = MAPPER.readTree(file.toFile());

        assertEquals(expected, actual, "Saved format");
    }

    private SessionState writeAndReadBackState1() {
        SessionSerialiser.write(file, state1);

        return SessionSerialiser.read(file).getState();
    }

    private SessionState state(final String name) {
        SessionState bean = new SessionState();
        SessionWord word1 = word("Word1", WordState.KNOWN, 3, "My Note", 0, 1);
        SessionWord word2 = word("Word2", WordState.UNSEEN, 2, null, 2, 3);

        bean.setName(name);
        bean.setOrderedUses(List.of(word1, word2));
        bean.setLines(List.of("Use 1", "Use 2", "Use 3", "Use 4"));

        return bean;
    }

    private SessionWord word(final String word, final WordState state, final int useCount, final String note, final Integer... lineNos) {
        SessionWord bean = new SessionWord();

        bean.setWordIdentifier(word);
        bean.setState(state);
        bean.setUseCount(useCount);
        bean.setNote(note);
        bean.setLineNos(List.of(lineNos));

        return bean;
    }
}
