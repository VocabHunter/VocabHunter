/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.main;

import io.github.vocabhunter.gui.dialogues.FileDialogue;
import io.github.vocabhunter.gui.dialogues.FileDialogueFactory;
import io.github.vocabhunter.gui.dialogues.FileDialogueImpl;
import io.github.vocabhunter.gui.dialogues.FileDialogueType;
import io.github.vocabhunter.gui.i18n.I18nManager;
import io.github.vocabhunter.gui.settings.SettingsManager;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import static io.github.vocabhunter.gui.dialogues.FileDialogueType.EXPORT_SELECTION;
import static io.github.vocabhunter.gui.dialogues.FileDialogueType.OPEN_SESSION;
import static io.github.vocabhunter.gui.dialogues.FileDialogueType.OPEN_WORD_LIST;
import static io.github.vocabhunter.gui.dialogues.FileDialogueType.SAVE_SESSION;
import static io.github.vocabhunter.gui.dialogues.FileFormatType.TYPES_EXPORTS;
import static io.github.vocabhunter.gui.dialogues.FileFormatType.TYPES_INPUT_DOCUMENTS;
import static io.github.vocabhunter.gui.dialogues.FileFormatType.TYPES_SESSIONS;
import static io.github.vocabhunter.gui.dialogues.FileFormatType.TYPES_WORD_GRIDS;

@Singleton
public class FileDialogueFactoryImpl implements FileDialogueFactory {
    private final I18nManager i18nManager;

    private final SettingsManager settingsManager;

    @Inject
    public FileDialogueFactoryImpl(final I18nManager i18nManager, final SettingsManager settingsManager) {
        this.i18nManager = i18nManager;
        this.settingsManager = settingsManager;
    }

    @Override
    public FileDialogue create(final FileDialogueType type, final Window window) {
        return switch (type) {
            case NEW_SESSION -> createNewSessionDialogue(window);
            case OPEN_SESSION -> createOpenSessionDialogue(window);
            case SAVE_SESSION -> createSaveSessionDialogue(window);
            case EXPORT_SELECTION -> createExportSelectionDialogue(window);
            case OPEN_WORD_LIST -> createOpenWordListDialogue(window);
        };
    }

    private FileDialogue createNewSessionDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, OPEN_SESSION, window, settingsManager, TYPES_INPUT_DOCUMENTS, FileChooser::showOpenDialog, SettingsManager::getDocumentsPath, SettingsManager::setDocumentsPath);
    }

    private FileDialogue createOpenSessionDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, OPEN_SESSION, window, settingsManager, TYPES_SESSIONS, FileChooser::showOpenDialog, SettingsManager::getSessionsPath, SettingsManager::setSessionsPath);
    }

    private FileDialogue createSaveSessionDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, SAVE_SESSION, window, settingsManager, TYPES_SESSIONS, FileChooser::showSaveDialog, SettingsManager::getSessionsPath, SettingsManager::setSessionsPath);
    }

    private FileDialogue createExportSelectionDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, EXPORT_SELECTION, window, settingsManager, TYPES_EXPORTS, FileChooser::showSaveDialog, SettingsManager::getExportPath, SettingsManager::setExportPath);
    }

    private FileDialogue createOpenWordListDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, OPEN_WORD_LIST, window, settingsManager, TYPES_WORD_GRIDS, FileChooser::showOpenDialog, SettingsManager::getWordListPath, SettingsManager::setWordListPath);
    }
}
