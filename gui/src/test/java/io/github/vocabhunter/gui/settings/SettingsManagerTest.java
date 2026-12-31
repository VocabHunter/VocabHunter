/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.settings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static io.github.vocabhunter.gui.i18n.SupportedLocale.SPANISH;
import static io.github.vocabhunter.gui.settings.SettingsManagerImpl.SETTINGS_JSON;
import static io.github.vocabhunter.gui.settings.VocabHunterSettings.DEFAULT_ALLOW_INITIAL_CAPITALS;
import static io.github.vocabhunter.gui.settings.VocabHunterSettings.DEFAULT_MINIMUM_LETTERS;
import static io.github.vocabhunter.gui.settings.VocabHunterSettings.DEFAULT_MINIMUM_OCCURRENCES;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SettingsManagerTest {
    private static final int UPDATE_INT_VALUE = 12_345;

    private final Path home = Path.of(System.getProperty("user.home"));

    private final WindowSettings windowSettings = buildWindowSettings();

    @TempDir
    private Path directory;

    private Path settingsFile;

    private Path dummyPath;

    private SettingsManager target;

    @BeforeEach
    public void setUp() {
        settingsFile = directory.resolve(SETTINGS_JSON);
        dummyPath = directory.resolve("dummy");
        target = new SettingsManagerImpl(settingsFile);
    }

    @Test
    public void testGetDefaultDocumentsPath() {
        validateGetDefaultPath(target::getDocumentsPath);
    }

    @Test
    public void testUpdateDocumentsPath() throws Exception {
        validateUpdatePath(target::getDocumentsPath, target::setDocumentsPath);
    }

    @Test
    public void testMissingDocumentsPath() {
        validateMissingPath(target::getDocumentsPath, target::setDocumentsPath);
    }

    @Test
    public void testGetDefaultSessionsPath() {
        validateGetDefaultPath(target::getSessionsPath);
    }

    @Test
    public void testUpdateSessionsPath() throws Exception {
        validateUpdatePath(target::getSessionsPath, target::setSessionsPath);
    }

    @Test
    public void testMissingSessionsPath() {
        validateMissingPath(target::getSessionsPath, target::setSessionsPath);
    }

    @Test
    public void testGetDefaultExportPath() {
        validateGetDefaultPath(target::getExportPath);
    }

    @Test
    public void testUpdateExportPath() throws Exception {
        validateUpdatePath(target::getExportPath, target::setExportPath);
    }

    @Test
    public void testMissingExportPath() {
        validateMissingPath(target::getExportPath, target::setExportPath);
    }

    @Test
    public void testGetDefaultWordListPath() {
        validateGetDefaultPath(target::getWordListPath);
    }

    @Test
    public void testUpdateWordListPath() throws Exception {
        validateUpdatePath(target::getWordListPath, target::setWordListPath);
    }

    @Test
    public void testMissingWordListPath() {
        validateMissingPath(target::getWordListPath, target::setWordListPath);
    }

    @Test
    public void testUpdateFilterMinimumLetters() {
        validateUpdateInt(target::getFilterMinimumLetters, target::setFilterMinimumLetters);
    }

    @Test
    public void testMissingFilterMinimumLetters() {
        validateMissingInt(target::getFilterMinimumLetters, DEFAULT_MINIMUM_LETTERS);
    }

    @Test
    public void testUpdateFilterMinimumOccurrences() {
        validateUpdateInt(target::getFilterMinimumOccurrences, target::setFilterMinimumOccurrences);
    }

    @Test
    public void testMissingFilterMinimumOccurrences() {
        validateMissingInt(target::getFilterMinimumOccurrences, DEFAULT_MINIMUM_OCCURRENCES);
    }

    @Test
    public void testUpdateAllowInitialCapitals() {
        target.setAllowInitialCapitals(false);
        assertFalse(target.isAllowInitialCapitals(), "Disallow initial capital");

        target.setAllowInitialCapitals(true);
        assertTrue(target.isAllowInitialCapitals(), "Allow initial capital");
    }

    @Test
    public void testMissingAllowInitialCapitals() {
        assertEquals(DEFAULT_ALLOW_INITIAL_CAPITALS, target.isAllowInitialCapitals(), "Missing initial capital");
    }

    @Test
    public void testMissingWindowSettings() {
        validateEmpty(target::getWindowSettings);
    }

    @Test
    public void testUpdateWindowSettings() {
        validateOptional(target::getWindowSettings, target::setWindowSettings, windowSettings);
    }

    @Test
    public void testMissingLocale() {
        validateEmpty(target::getLocale);
    }

    @Test
    public void testUpdateLocale() {
        validateOptional(target::getLocale, target::setLocale, SPANISH);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "null"})
    public void testUnreadableSettings(final String json) throws Exception {
        Files.writeString(settingsFile, json);

        validateGetDefaultPath(target::getSessionsPath);
    }

    private void validateGetDefaultPath(final Supplier<Path> getter) {
        Path path = getter.get();

        assertEquals(home, path, "Default path");
    }

    private void validateUpdatePath(final Supplier<Path> getter, final Consumer<Path> setter) throws Exception {
        Files.createDirectories(dummyPath);
        validate(getter, setter, dummyPath);
    }

    private void validateMissingPath(final Supplier<Path> getter, final Consumer<Path> setter) {
        validate(getter, setter, home);
    }

    private <T> void validateOptional(final Supplier<Optional<T>> getter, final Consumer<T> setter, final T value) {
        setter.accept(value);

        assertEquals(Optional.of(value), getter.get(), "Saved value");
    }

    private void validate(final Supplier<Path> getter, final Consumer<Path> setter, final Path expected) {
        Path value = dummyPath;
        validate(getter, setter, expected, value);
    }

    private <T> void validate(final Supplier<T> getter, final Consumer<T> setter, final T expected, final T value) {
        setter.accept(value);
        T path = getter.get();

        assertEquals(expected, path, "Saved value");
    }

    private void validateMissingInt(final Supplier<Integer> getter, final int expected) {
        int actual = getter.get();

        assertEquals(expected, actual, "Default int");
    }

    private void validateUpdateInt(final Supplier<Integer> getter, final Consumer<Integer> setter) {
        setter.accept(UPDATE_INT_VALUE);
        int actual = getter.get();

        assertEquals(UPDATE_INT_VALUE, actual, "Updated int");
    }

    private void validateEmpty(final Supplier<Optional<?>> getter) {
        assertEquals(Optional.empty(), getter.get(), "Empty");
    }

    private WindowSettings buildWindowSettings() {
        WindowSettings settings = new WindowSettings();

        settings.setX(1);
        settings.setY(2);
        settings.setWidth(3);
        settings.setHeight(4);
        settings.setSplitUsePosition(5);
        settings.setSplitWordPosition(6);

        return settings;
    }
}
