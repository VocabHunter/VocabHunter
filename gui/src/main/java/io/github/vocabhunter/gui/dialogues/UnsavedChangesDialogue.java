/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.dialogues;

import io.github.vocabhunter.gui.common.UnsavedResponse;
import io.github.vocabhunter.gui.i18n.I18nKey;
import io.github.vocabhunter.gui.i18n.I18nManager;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.github.vocabhunter.gui.i18n.I18nKey.FILE_BUTTON_CANCEL;
import static io.github.vocabhunter.gui.i18n.I18nKey.FILE_BUTTON_DISCARD;
import static io.github.vocabhunter.gui.i18n.I18nKey.FILE_BUTTON_SAVE;
import static io.github.vocabhunter.gui.i18n.I18nKey.FILE_MODIFIED;
import static io.github.vocabhunter.gui.i18n.I18nKey.FILE_UNSAVED;

public class UnsavedChangesDialogue {
    private static final String ALERT_ID = "unsavedChanges";

    private final String filename;

    private final I18nManager i18nManager;

    public UnsavedChangesDialogue(final String filename, final I18nManager i18nManager) {
        this.filename = filename;
        this.i18nManager = i18nManager;
    }

    public UnsavedResponse showDialogue() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        String message = i18nManager.text(FILE_MODIFIED, filename);
        Map<ButtonType, UnsavedResponse> map = unsavedResponseMap();

        alert.setTitle(i18nManager.text(FILE_UNSAVED));
        alert.setHeaderText(message);
        alert.getButtonTypes().setAll(map.keySet());
        alert.getDialogPane().setId(ALERT_ID);

        return alert.showAndWait()
            .map(map::get)
            .orElse(UnsavedResponse.CANCEL);
    }

    private Map<ButtonType, UnsavedResponse> unsavedResponseMap() {
        Map<ButtonType, UnsavedResponse> map = new LinkedHashMap<>();

        addButton(map, FILE_BUTTON_SAVE, UnsavedResponse.SAVE);
        addButton(map, FILE_BUTTON_DISCARD, UnsavedResponse.DISCARD);
        addButton(map, FILE_BUTTON_CANCEL, UnsavedResponse.CANCEL);

        return map;
    }

    private void addButton(final Map<ButtonType, UnsavedResponse> map, final I18nKey key, final UnsavedResponse response) {
        map.put(new ButtonType(i18nManager.text(key)), response);
    }
}
