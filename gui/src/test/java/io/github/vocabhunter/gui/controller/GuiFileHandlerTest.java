package io.github.vocabhunter.gui.controller;

import io.github.vocabhunter.analysis.session.SessionState;
import io.github.vocabhunter.gui.common.GuiTaskHandlerForTesting;
import io.github.vocabhunter.gui.common.UnsavedResponse;
import io.github.vocabhunter.gui.dialogues.DialogueTool;
import io.github.vocabhunter.gui.dialogues.FileChoice;
import io.github.vocabhunter.gui.dialogues.FileDialogue;
import io.github.vocabhunter.gui.dialogues.FileDialogueFactory;
import io.github.vocabhunter.gui.dialogues.FileDialogueType;
import io.github.vocabhunter.gui.dialogues.FileFormatType;
import io.github.vocabhunter.gui.dialogues.UnsavedChangesDialogue;
import io.github.vocabhunter.gui.model.MainModel;
import io.github.vocabhunter.gui.services.SessionFileService;
import io.github.vocabhunter.gui.status.StatusManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.Optional;

import static io.github.vocabhunter.gui.dialogues.FileDialogueType.EXPORT_SELECTION;
import static io.github.vocabhunter.gui.dialogues.FileDialogueType.NEW_SESSION;
import static io.github.vocabhunter.gui.dialogues.FileDialogueType.OPEN_SESSION;
import static io.github.vocabhunter.gui.dialogues.FileDialogueType.SAVE_SESSION;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GuiFileHandlerTest {
    private static final Path CHOSEN_FILE = Path.of("chosen");

    private static final Path SESSION_FILE = Path.of("chosen.wordy");

    private final SessionState sessionState = new SessionState();

    @Mock
    private FileDialogueFactory fileDialogueFactory;

    @Mock
    private FileDialogue fileDialogue;

    @Mock
    private StatusManager statusManager;

    @Mock
    private DialogueTool dialogueTool;

    @Mock
    private UnsavedChangesDialogue unsavedChangesDialogue;

    @Mock
    private SessionFileService sessionFileService;

    @Mock
    private SessionStateHandler sessionStateHandler;

    @Spy
    private MainModel model;

    @Spy
    private GuiTaskHandlerForTesting guiTaskHandler;

    @InjectMocks
    private GuiFileHandler target;

    @Test
    public void testOpenCancelled() {
        when(statusManager.beginOpenSession()).thenReturn(true);

        validateCancelled(OPEN_SESSION, target::handleOpenSession);
    }

    @Test
    public void testNewCancelled() {
        when(statusManager.beginNewSession()).thenReturn(true);

        validateCancelled(NEW_SESSION, target::handleNewSession);
    }

    @Test
    public void testSaveUntitledCancelled() {
        when(statusManager.beginSaveSession()).thenReturn(true);

        validateCancelled(SAVE_SESSION, target::handleSave);
    }

    @Test
    public void testSaveAsCancelled() {
        when(statusManager.beginSaveSession()).thenReturn(true);

        validateCancelled(SAVE_SESSION, target::handleSaveAs);
    }

    @Test
    public void testExportCancelled() {
        when(statusManager.beginExport()).thenReturn(true);

        validateCancelled(EXPORT_SELECTION, target::handleExportWithNotes);
    }

    @Test
    public void testSaveExistingFile() {
        model.setSessionFile(SESSION_FILE);
        when(statusManager.beginSaveSession()).thenReturn(true);
        doNothing().when(guiTaskHandler).executeInBackground(any());

        target.handleSave();

        assertAll(
            () -> verify(statusManager).performAction(SESSION_FILE),
            () -> verify(guiTaskHandler).executeInBackground(any()),
            () -> verifyNoInteractions(fileDialogueFactory)
        );
    }

    @Test
    public void testOpenUnsavedCancelled() {
        setUpNamed(UnsavedResponse.CANCEL);
        when(statusManager.beginOpenSession()).thenReturn(true);

        target.handleOpenSession();

        assertAll(
            () -> verify(statusManager).completeAction(),
            () -> verifyNoInteractions(fileDialogueFactory)
        );
    }

    @Test
    public void testUnsavedUntitledSaved() {
        setUpSessionState();
        setUpUntitled();
        setUpFileDialogue(SAVE_SESSION, Optional.of(new FileChoice(CHOSEN_FILE, FileFormatType.SESSION)));

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertTrue(isContinued, "Continued"),
            () -> assertEquals(Optional.of(SESSION_FILE), model.getSessionFile(), "Session file"),
            () -> assertTrue(model.isChangesSaved(), "Changes saved"),
            () -> verify(sessionFileService).write(SESSION_FILE, sessionState)
        );
    }

    @Test
    public void testUnsavedUntitledCancelled() {
        setUpUntitled();
        setUpFileDialogue(SAVE_SESSION, Optional.empty());

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertFalse(isContinued, "Stopped"),
            () -> assertEquals(Optional.empty(), model.getSessionFile(), "No session file"),
            () -> verifyNoInteractions(sessionFileService)
        );
    }

    @Test
    public void testUnsavedFileSaved() {
        setUpSessionState();
        setUpNamed(UnsavedResponse.SAVE);

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertTrue(isContinued, "Continued"),
            () -> verify(sessionFileService).write(SESSION_FILE, sessionState),
            () -> verifyNoInteractions(fileDialogueFactory)
        );
    }

    @Test
    public void testUnsavedFileCancelled() {
        setUpNamed(UnsavedResponse.CANCEL);

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertFalse(isContinued, "Stopped"),
            () -> verifyNoInteractions(sessionFileService)
        );
    }

    private void setUpSessionState() {
        when(sessionStateHandler.getSessionState()).thenReturn(sessionState);
    }

    private void setUpUntitled() {
        model.setChangesSaved(false);
        when(dialogueTool.untitledUnsavedChangesDialogue()).thenReturn(unsavedChangesDialogue);
        when(unsavedChangesDialogue.showDialogue()).thenReturn(UnsavedResponse.SAVE);
    }

    private void setUpNamed(final UnsavedResponse response) {
        model.setChangesSaved(false);
        model.setSessionFile(SESSION_FILE);
        when(dialogueTool.unsavedChangesDialogue(SESSION_FILE)).thenReturn(unsavedChangesDialogue);
        when(unsavedChangesDialogue.showDialogue()).thenReturn(response);
    }

    private void setUpFileDialogue(final FileDialogueType type, final Optional<FileChoice> choice) {
        when(fileDialogueFactory.create(eq(type), any())).thenReturn(fileDialogue);
        when(fileDialogue.chooseFile()).thenReturn(choice);
    }

    private void validateCancelled(final FileDialogueType type, final Runnable action) {
        setUpFileDialogue(type, Optional.empty());

        action.run();

        assertAll(
            () -> verify(guiTaskHandler).pauseThenExecuteOnGuiThread(any()),
            () -> verify(statusManager).completeAction(),
            () -> verify(statusManager, never()).performAction(any()),
            () -> verifyNoInteractions(sessionFileService)
        );
    }
}
