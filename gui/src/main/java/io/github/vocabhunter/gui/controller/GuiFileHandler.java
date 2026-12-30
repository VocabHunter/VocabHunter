/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.controller;

import io.github.vocabhunter.analysis.session.EnrichedSessionState;
import io.github.vocabhunter.analysis.session.FileNameTool;
import io.github.vocabhunter.analysis.session.SessionState;
import io.github.vocabhunter.gui.common.GuiTaskHandler;
import io.github.vocabhunter.gui.dialogues.DialogueTool;
import io.github.vocabhunter.gui.dialogues.FileChoice;
import io.github.vocabhunter.gui.dialogues.FileDialogueFactory;
import io.github.vocabhunter.gui.dialogues.FileDialogueType;
import io.github.vocabhunter.gui.dialogues.UnsavedChangesDialogue;
import io.github.vocabhunter.gui.model.MainModel;
import io.github.vocabhunter.gui.model.SessionModel;
import io.github.vocabhunter.gui.services.SessionFileService;
import io.github.vocabhunter.gui.status.GuiTask;
import io.github.vocabhunter.gui.status.StatusManager;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Optional;

@Singleton
public class GuiFileHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GuiFileHandler.class);

    private Stage stage;

    @Inject
    private FileDialogueFactory fileDialogueFactory;

    @Inject
    private SessionFileService sessionFileService;

    @Inject
    private StatusManager statusManager;

    @Inject
    private MainModel model;

    @Inject
    private SessionStateHandler sessionStateHandler;

    @Inject
    private GuiTaskHandler guiTaskHandler;

    @Inject
    private DialogueTool dialogueTool;

    public void initialise(final Stage stage) {
        this.stage = stage;
    }

    public void handleExportWithNotes() {
        handleExport(true);
    }

    public void handleExportWithoutNotes() {
        handleExport(false);
    }

    private void handleExport(final boolean isNoteIncluded) {
        if (statusManager.beginExport()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(() -> processExport(isNoteIncluded));
        }
    }

    private void processExport(final boolean isNoteIncluded) {
        chooseFile(FileDialogueType.EXPORT_SELECTION)
            .ifPresentOrElse(file -> processExport(file, isNoteIncluded), statusManager::completeAction);
    }

    private void processExport(final Path file, final boolean isNoteIncluded) {
        statusManager.performAction(file);

        Path fileWithSuffix = FileNameTool.ensureExportFileHasSuffix(file);
        SessionState sessionState = sessionStateHandler.getSessionState();
        GuiTask<Boolean> task = new GuiTask<>(
            guiTaskHandler,
            statusManager,
            () -> exportSelection(fileWithSuffix, sessionState, isNoteIncluded),
            e -> dialogueTool.errorOnExport(fileWithSuffix, e)
        );

        guiTaskHandler.executeInBackground(task);
    }

    private boolean exportSelection(final Path file, final SessionState sessionState, final boolean isNoteIncluded) {
        LOG.info("Exporting to file '{}' (Notes included: {})", file, isNoteIncluded);
        sessionFileService.exportSelection(sessionState, file, isNoteIncluded);

        return true;
    }

    public void processOpenOrNew(final Path file) {
        if (statusManager.beginOpenSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(() -> processOpenOrNewInternal(file));
        }
    }

    private void processOpenOrNewInternal(final Path file) {
        if (unsavedChangesCheck()) {
            LOG.info("Opening file '{}'", file);

            GuiTask<EnrichedSessionState> task = new GuiTask<>(
                guiTaskHandler,
                statusManager,
                () -> sessionFileService.createOrOpenSession(file),
                this::finishOpen,
                e -> dialogueTool.errorOnOpen(file, e));

            guiTaskHandler.executeInBackground(task);
        } else {
            statusManager.completeAction();
        }
    }

    public void handleOpenSession() {
        if (statusManager.beginOpenSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(this::processOpenSession);
        }
    }

    private void processOpenSession() {
        checkUnsavedChangesAndChooseFile(FileDialogueType.OPEN_SESSION)
            .ifPresentOrElse(this::processOpenSession, statusManager::completeAction);
    }

    private void processOpenSession(final Path file) {
        statusManager.performAction(file);
        LOG.info("Opening session file '{}'", file);

        GuiTask<EnrichedSessionState> task = new GuiTask<>(
            guiTaskHandler,
            statusManager,
            () -> sessionFileService.read(file),
            this::finishOpen,
            e -> dialogueTool.errorOnOpen(file, e));

        guiTaskHandler.executeInBackground(task);
    }

    public void handleNewSession() {
        if (statusManager.beginNewSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(this::processNewSession);
        }
    }

    private void processNewSession() {
        checkUnsavedChangesAndChooseFile(FileDialogueType.NEW_SESSION)
            .ifPresentOrElse(this::processNewSession, statusManager::completeAction);
    }

    private void processNewSession(final Path file) {
        statusManager.performAction(file);
        LOG.info("New session from '{}'", file);

        GuiTask<EnrichedSessionState> task = new GuiTask<>(
            guiTaskHandler,
            statusManager,
            () -> sessionFileService.createNewSession(file),
            this::finishOpen,
            e -> dialogueTool.errorOnOpen(file, e));

        guiTaskHandler.executeInBackground(task);
    }

    private void finishOpen(final EnrichedSessionState enrichedState) {
        SessionState state = enrichedState.getState();
        SessionModel sessionModel = sessionStateHandler.addSession(state);

        model.replaceSessionModel(state, sessionModel);
        enrichedState.getFile().ifPresent(model::setSessionFile);
        statusManager.replaceSession(sessionModel.getPosition(), sessionModel.getProgress());
    }

    public void handleSave() {
        model.getSessionFile()
            .ifPresentOrElse(this::handleSave, this::handleSaveAs);
    }

    private void handleSave(final Path file) {
        if (statusManager.beginSaveSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(() -> processSave(file));
        }
    }

    public void handleSaveAs() {
        if (statusManager.beginSaveSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(this::processSaveAs);
        }
    }

    private void processSaveAs() {
        chooseSaveFile()
            .ifPresentOrElse(this::processSaveAs, statusManager::completeAction);
    }

    private void processSaveAs(final Path file) {
        model.setSessionFile(file);
        processSave(file);
    }

    private void processSave(final Path file) {
        statusManager.performAction(file);
        LOG.info("Saving file '{}'", file);

        SessionState sessionState = sessionStateHandler.getSessionState();
        GuiTask<Boolean> task = new GuiTask<>(
            guiTaskHandler,
            statusManager,
            () -> saveFile(file, sessionState),
            _ -> model.setChangesSaved(true),
            e -> dialogueTool.errorOnSave(file, e)
        );

        guiTaskHandler.executeInBackground(task);
    }

    private boolean saveFile(final Path file, final SessionState sessionState) {
        sessionFileService.write(file, sessionState);

        return true;
    }

    private Optional<Path> checkUnsavedChangesAndChooseFile(final FileDialogueType type) {
        if (unsavedChangesCheck()) {
            return chooseFile(type);
        } else {
            return Optional.empty();
        }
    }

    private Optional<Path> chooseSaveFile() {
        return chooseFile(FileDialogueType.SAVE_SESSION)
            .map(FileNameTool::ensureSessionFileHasSuffix);
    }

    private Optional<Path> chooseFile(final FileDialogueType type) {
        return fileDialogueFactory.create(type, stage)
            .chooseFile()
            .map(FileChoice::file);
    }

    public boolean unsavedChangesCheck() {
        if (model.isChangesSaved()) {
            return true;
        } else {
            UnsavedChangesDialogue dialogue = model.getSessionFile()
                .map(dialogueTool::unsavedChangesDialogue)
                .orElseGet(dialogueTool::untitledUnsavedChangesDialogue);

            return switch (dialogue.showDialogue()) {
                case SAVE -> saveChanges();
                case DISCARD -> true;
                case CANCEL -> false;
            };
        }
    }

    private boolean saveChanges() {
        Optional<Path> file = model.getSessionFile();

        if (file.isPresent()) {
            saveChangesInternal(file.get());

            return true;
        } else {
            return saveChangesAs();
        }
    }

    private boolean saveChangesAs() {
        return chooseSaveFile()
            .map(this::saveChangesAs)
            .orElse(false);
    }

    private boolean saveChangesAs(final Path file) {
        model.setSessionFile(file);

        return saveChangesInternal(file);
    }

    private boolean saveChangesInternal(final Path file) {
        try {
            LOG.info("Saving file '{}'", file);
            sessionFileService.write(file, sessionStateHandler.getSessionState());
            model.setChangesSaved(true);

            return true;
        } catch (final RuntimeException e) {
            dialogueTool.errorOnSave(file, e);

            return false;
        }
    }
}
