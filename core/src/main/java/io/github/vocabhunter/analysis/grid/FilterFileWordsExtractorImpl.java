/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.grid;

import io.github.vocabhunter.analysis.session.SessionWordsTool;
import io.github.vocabhunter.analysis.settings.DocumentListedFile;
import io.github.vocabhunter.analysis.settings.ExcelListedFile;
import io.github.vocabhunter.analysis.settings.ListedFile;
import io.github.vocabhunter.analysis.settings.SessionListedFile;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static io.github.vocabhunter.analysis.session.FileNameTool.filename;

@Singleton
public class FilterFileWordsExtractorImpl implements FilterFileWordsExtractor {
    private static final Logger LOG = LoggerFactory.getLogger(FilterFileWordsExtractorImpl.class);

    private static final Set<Integer> FIRST_COLUMN = Set.of(0);

    private final SessionWordsTool sessionWordsTool;

    private final GridWordsExtractor gridWordsExtractor;

    private final TextGridManager textGridManager;

    @Inject
    public FilterFileWordsExtractorImpl(final SessionWordsTool sessionWordsTool, final GridWordsExtractor gridWordsExtractor, final TextGridManager textGridManager) {
        this.sessionWordsTool = sessionWordsTool;
        this.gridWordsExtractor = gridWordsExtractor;
        this.textGridManager = textGridManager;
    }

    @Override
    public List<String> extract(final ListedFile file) {
        Instant start = Instant.now();
        List<String> result = extractWords(file);
        Instant end = Instant.now();
        Duration duration = Duration.between(start, end);

        LOG.info("Read filter file and found {} words in {}ms ({})", result.size(), duration.toMillis(), filename(file.file()));

        return result;
    }

    private List<String> extractWords(final ListedFile listedFile) {
        return switch (listedFile) {
            case SessionListedFile file -> extractSession(file);
            case ExcelListedFile file -> extractExcel(file);
            case DocumentListedFile file -> extractDocument(file);
        };
    }

    private List<String> extractSession(final SessionListedFile file) {
        if (file.includeUnknown()) {
            return sessionWordsTool.seenWords(file.file());
        } else {
            return sessionWordsTool.knownWords(file.file());
        }
    }

    private List<String> extractExcel(final ExcelListedFile file) {
        TextGrid grid = textGridManager.readExcel(file.file());

        return gridWordsExtractor.words(grid.lines(), file.columns());
    }

    private List<String> extractDocument(final DocumentListedFile file) {
        TextGrid grid = textGridManager.readDocument(file.file());

        return gridWordsExtractor.words(grid.lines(), FIRST_COLUMN);
    }
}
