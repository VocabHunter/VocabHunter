/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.main;

import com.google.inject.AbstractModule;
import com.google.inject.Module;
import io.github.vocabhunter.analysis.core.CoreConstants;
import io.github.vocabhunter.analysis.core.VocabHunterException;
import io.github.vocabhunter.analysis.session.EnrichedSessionState;
import io.github.vocabhunter.analysis.session.SessionSerialiser;
import io.github.vocabhunter.analysis.settings.FileListManager;
import io.github.vocabhunter.analysis.settings.FileListManagerImpl;
import io.github.vocabhunter.gui.common.GuiTaskHandler;
import io.github.vocabhunter.gui.common.GuiTaskHandlerForTesting;
import io.github.vocabhunter.gui.common.Placement;
import io.github.vocabhunter.gui.dialogues.FileChoice;
import io.github.vocabhunter.gui.dialogues.FileDialogue;
import io.github.vocabhunter.gui.dialogues.FileDialogueFactory;
import io.github.vocabhunter.gui.dialogues.FileDialogueType;
import io.github.vocabhunter.gui.dialogues.FileFormatType;
import io.github.vocabhunter.gui.i18n.I18nKey;
import io.github.vocabhunter.gui.services.EnvironmentManager;
import io.github.vocabhunter.gui.services.PlacementManager;
import io.github.vocabhunter.gui.services.WebPageTool;
import io.github.vocabhunter.gui.settings.SettingsManager;
import io.github.vocabhunter.gui.settings.SettingsManagerImpl;
import javafx.scene.input.Clipboard;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxRobot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static io.github.vocabhunter.gui.main.GuiTestConstants.WINDOW_HEIGHT;
import static io.github.vocabhunter.gui.main.GuiTestConstants.WINDOW_WIDTH;
import static io.github.vocabhunter.gui.main.GuiWaitTool.readFx;
import static io.github.vocabhunter.test.core.TestResourceTool.copyResource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testfx.api.FxToolkit.registerPrimaryStage;
import static org.testfx.api.FxToolkit.setupApplication;

@ExtendWith(MockitoExtension.class)
@Timeout(value = 5, unit = TimeUnit.MINUTES)
@SuppressWarnings("PMD.UnitTestShouldIncludeAssert") // The steps make the assertions
public class GuiTest implements GuiTestValidator {
    @TempDir
    private Path directory;

    @Mock
    private EnvironmentManager environmentManager;

    @Mock
    private PlacementManager placementManager;

    @Mock
    private FileDialogueFactory fileDialogueFactory;

    @Mock
    private FileDialogue fileDialogue;

    @Mock
    private WebPageTool webPageTool;

    @Captor
    private ArgumentCaptor<I18nKey> webPageCaptor;

    @BeforeAll
    public static void setupSpec() throws Exception {
        registerPrimaryStage();
    }

    @BeforeEach
    public void setUp() throws Exception {
        when(environmentManager.useSystemMenuBar()).thenReturn(false);
        when(environmentManager.isExitOptionShown()).thenReturn(true);
        when(placementManager.getMainWindow()).thenReturn(new Placement(WINDOW_WIDTH, WINDOW_HEIGHT));

        Path settingsFile = directory.resolve(SettingsManagerImpl.SETTINGS_JSON);
        SettingsManager settingsManager = new SettingsManagerImpl(settingsFile);
        Path fileListManagerFile = directory.resolve(FileListManagerImpl.SETTINGS_JSON);
        FileListManager fileListManager = new FileListManagerImpl(fileListManagerFile);

        CoreGuiModule coreModule = new CoreGuiModule();
        Module testModule = new AbstractModule() {
            @Override
            protected void configure() {
                bind(SettingsManager.class).toInstance(settingsManager);
                bind(FileListManager.class).toInstance(fileListManager);
                bind(FileDialogueFactory.class).toInstance(fileDialogueFactory);
                bind(EnvironmentManager.class).toInstance(environmentManager);
                bind(PlacementManager.class).toInstance(placementManager);
                bind(WebPageTool.class).toInstance(webPageTool);
                bind(GuiTaskHandler.class).to(GuiTaskHandlerForTesting.class);
            }
        };
        VocabHunterGuiExecutable.installLogBridge();
        VocabHunterGuiExecutable.setModules(coreModule, testModule);

        setupApplication(VocabHunterGuiExecutable.class);
    }

    @Override
    public void setUpFileDialogue(final FileDialogueType dialogueType, final FileFormatType fileType, final String file) {
        try {
            setUpFileDialogue(dialogueType, fileType, copyResource(directory, file));
        } catch (final IOException e) {
            String message = "Unable to open file %s".formatted(file);

            throw new VocabHunterException(message, e);
        }
    }

    @Override
    public void setUpFileDialogue(final FileDialogueType dialogueType, final FileFormatType fileType, final Path file) {
        when(fileDialogueFactory.create(eq(dialogueType), any(Stage.class))).thenReturn(fileDialogue);
        when(fileDialogue.chooseFile()).thenReturn(Optional.of(new FileChoice(file, fileType)));
    }

    @Test
    public void testWalkThrough() {
        GuiTestSteps steps = new GuiTestSteps(new FxRobot(), this, directory);

        steps.part1OpenApplication();
        steps.part2BasicWalkThrough();
        steps.part3Progress();
        steps.part4StartNewSessionAndFilter();
        steps.part5ReopenFirstSession();
        steps.part6ErrorHandling();
        steps.part7AboutDialogue();
        steps.part8WebLinks();
        steps.part9Search();
        steps.part10SwitchLanguage();
        steps.part11Exit();
    }

    @Override
    public void validateExportFile(final Path file, final String... lines) {
        List<String> document = readFile(file);

        assertEquals(List.of(lines), document, "Export file content");
    }

    @Override
    public void validateClipboardContent(final String expectedText) {
        String actualText = readFx(this::collectCurrentClipboardText);

        assertEquals(expectedText, actualText, "Validate clipboard content");
    }

    private String collectCurrentClipboardText() {
        Clipboard clipboard = Clipboard.getSystemClipboard();

        return clipboard.getString();
    }

    @Override
    public void validateWebPage(final I18nKey key) {
        verify(webPageTool, atLeastOnce()).showWebPage(webPageCaptor.capture());
        assertEquals(key, webPageCaptor.getValue(), "Website");
    }

    private List<String> readFile(final Path file) {
        try {
            return Files.readAllLines(file, CoreConstants.CHARSET);
        } catch (final IOException e) {
            String message = "Unable to read file %s"
                .formatted(file);

            throw new VocabHunterException(message, e);
        }
    }

    @Override
    public void validateSavedSession(final Path file, final String name) {
        EnrichedSessionState state = SessionSerialiser.read(file);

        assertEquals(name, state.getState().getName(), "Session state name");
    }
}
