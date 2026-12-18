/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.gui.services;

import io.github.vocabhunter.analysis.settings.DocumentListedFile;
import io.github.vocabhunter.analysis.settings.ExcelListedFile;
import io.github.vocabhunter.analysis.settings.ListedFile;
import io.github.vocabhunter.analysis.settings.SessionListedFile;
import io.github.vocabhunter.gui.model.FilterFileMode;
import io.github.vocabhunter.gui.model.FilterFileModel;

import java.nio.file.Path;
import java.util.Set;

public class FilterFileModelTranslatorImpl implements FilterFileModelTranslator {
    @Override
    public ListedFile fromModel(final FilterFileModel model) {
        FilterFileMode mode = model.getMode();
        Path file = model.getFile();

        return switch (mode) {
            case SESSION_KNOWN -> new SessionListedFile(file, false);
            case SESSION_SEEN -> new SessionListedFile(file, true);
            case EXCEL -> new ExcelListedFile(file, model.getColumns());
            case DOCUMENT -> new DocumentListedFile(file);
        };
    }

    @Override
    public FilterFileModel toModel(final ListedFile listedFile) {
        return switch (listedFile) {
            case SessionListedFile(Path file, boolean includeUnknown) -> new FilterFileModel(file, sessionMode(includeUnknown), Set.of());
            case ExcelListedFile(Path file, Set<Integer> columns) -> new FilterFileModel(file, FilterFileMode.EXCEL, columns);
            case DocumentListedFile(Path file) -> new FilterFileModel(file, FilterFileMode.DOCUMENT, Set.of(0));
        };
    }

    private FilterFileMode sessionMode(final boolean includeUnknown) {
        if (includeUnknown) {
            return FilterFileMode.SESSION_SEEN;
        } else {
            return FilterFileMode.SESSION_KNOWN;
        }
    }
}
