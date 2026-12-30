package io.github.vocabhunter.gui.dialogues;

import io.github.vocabhunter.gui.i18n.I18nManager;
import io.github.vocabhunter.gui.i18n.I18nManagerImpl;
import io.github.vocabhunter.gui.settings.SettingsManager;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.BiFunction;

import static io.github.vocabhunter.gui.dialogues.FileDialogueType.OPEN_WORD_LIST;
import static io.github.vocabhunter.gui.dialogues.FileFormatType.SPREADSHEET;
import static io.github.vocabhunter.gui.dialogues.FileFormatType.TYPES_WORD_GRIDS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FileDialogueImplTest {
    private final I18nManager i18nManager = I18nManagerImpl.createForDefaultLocale();

    @TempDir
    private Path directory;

    @Mock
    private SettingsManager settingsManager;

    @Mock
    private Window window;

    private Path file;

    @BeforeEach
    public void setUp() {
        file = directory.resolve("words.xlsx");
        when(settingsManager.getWordListPath()).thenReturn(directory);
    }

    @Test
    public void testFileChosen() {
        Optional<FileChoice> actual = chooseFile((chooser, _) -> chooseSpreadsheet(chooser));

        assertAll(
            () -> assertEquals(Optional.of(new FileChoice(file, SPREADSHEET)), actual, "Chosen file"),
            () -> verify(settingsManager).setWordListPath(directory)
        );
    }

    @Test
    public void testCancelled() {
        Optional<FileChoice> actual = chooseFile((_, _) -> null);

        assertAll(
            () -> assertEquals(Optional.empty(), actual, "No file"),
            () -> verify(settingsManager, never()).setWordListPath(any())
        );
    }

    private Optional<FileChoice> chooseFile(final BiFunction<FileChooser, Window, File> openFunction) {
        FileDialogue target = new FileDialogueImpl(
            i18nManager, OPEN_WORD_LIST, window, settingsManager, TYPES_WORD_GRIDS, openFunction, SettingsManager::getWordListPath, SettingsManager::setWordListPath);

        return target.chooseFile();
    }

    private File chooseSpreadsheet(final FileChooser chooser) {
        chooser.setSelectedExtensionFilter(chooser.getExtensionFilters().getLast());

        return file.toFile();
    }
}
