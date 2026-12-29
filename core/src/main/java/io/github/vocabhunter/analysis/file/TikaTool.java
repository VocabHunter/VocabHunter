/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.file;

import io.github.vocabhunter.analysis.core.VocabHunterException;
import jakarta.inject.Singleton;
import org.apache.tika.exception.TikaException;
import org.apache.tika.exception.ZeroByteFileException;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.apache.tika.sax.SAXOutputConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Path;

import static io.github.vocabhunter.analysis.session.FileNameTool.filename;

@Singleton
public class TikaTool implements TextReader {
    private static final Logger LOG = LoggerFactory.getLogger(TikaTool.class);

    @Override
    public String read(final Path file) {
        Metadata metadata = new Metadata();

        try (TikaInputStream in = TikaInputStream.get(file, metadata)) {
            BodyContentHandler handler = new BodyContentHandler(-1);

            new AutoDetectParser().parse(in, handler, metadata, parseContext());

            return handler.toString();
        } catch (ZeroByteFileException e) {
            LOG.debug("Empty file", e);

            return "";
        } catch (IOException | SAXException | TikaException e) {
            String message = "Unable to read file '%s'"
                .formatted(filename(file));

            throw new VocabHunterException(message, e);
        }
    }

    private ParseContext parseContext() {
        SAXOutputConfig outputConfig = new SAXOutputConfig();
        ParseContext context = new ParseContext();

        outputConfig.setWriteFileNameToContent(false);
        context.set(SAXOutputConfig.class, outputConfig);

        return context;
    }
}
