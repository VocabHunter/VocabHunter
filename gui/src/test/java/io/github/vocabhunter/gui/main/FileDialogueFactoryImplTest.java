package io.github.vocabhunter.gui.main;

import io.github.vocabhunter.gui.dialogues.FileDialogue;
import io.github.vocabhunter.gui.dialogues.FileDialogueImpl;
import io.github.vocabhunter.gui.dialogues.FileDialogueType;
import io.github.vocabhunter.gui.i18n.I18nManager;
import io.github.vocabhunter.gui.i18n.I18nManagerImpl;
import io.github.vocabhunter.gui.settings.SettingsManager;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@ExtendWith(MockitoExtension.class)
public class FileDialogueFactoryImplTest {
    private final I18nManager i18nManager = I18nManagerImpl.createForDefaultLocale();

    @Mock
    private SettingsManager settingsManager;

    @Mock
    private Window window;

    private FileDialogueFactoryImpl target;

    @BeforeEach
    public void setUp() {
        target = new FileDialogueFactoryImpl(i18nManager, settingsManager);
    }

    @ParameterizedTest
    @EnumSource(FileDialogueType.class)
    public void testCreate(final FileDialogueType type) {
        FileDialogue dialogue = target.create(type, window);

        assertInstanceOf(FileDialogueImpl.class, dialogue);
    }
}
