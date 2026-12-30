/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.model;

import io.github.vocabhunter.analysis.session.FileNameTool;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableNumberValue;

import java.nio.file.Path;

public abstract class AbstractFilterModel {
    private final SimpleObjectProperty<Path> file = new SimpleObjectProperty<>();

    private final SimpleStringProperty filename = new SimpleStringProperty();

    private final SimpleBooleanProperty error = new SimpleBooleanProperty();

    protected AbstractFilterModel(final Path file) {
        this.file.set(file);
    }

    protected void replaceContent(final Path file) {
        this.file.set(file);
    }

    protected void bindValues() {
        error.bind(Bindings.equal(wordCountProperty(), 0));
        filename.bind(file.map(FileNameTool::filename));
    }

    public abstract ObservableNumberValue wordCountProperty();

    public int getWordCount() {
        return wordCountProperty().intValue();
    }

    public Path getFile() {
        return file.get();
    }

    public ReadOnlyStringProperty filenameProperty() {
        return filename;
    }

    public String getFilename() {
        return filename.get();
    }

    public ReadOnlyBooleanProperty errorProperty() {
        return error;
    }

    public boolean isError() {
        return error.get();
    }
}
