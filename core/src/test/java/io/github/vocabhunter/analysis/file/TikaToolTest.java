/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.vocabhunter.analysis.file;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static io.github.vocabhunter.test.core.TestResourceTool.resourcePath;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TikaToolTest {
    private static final Pattern SPACE_PATTERN = Pattern.compile("\\s+");

    private static final String TEXT = """
        The quick brown fox jumped over the lazy dog's back. \
        Now is the time for all good men to come to the aid of the party. \
        This is a simple test document.""";

    private static final String CRAFTED_PDF = """
        %PDF-1.7
        1 0 obj
        <</Type/Catalog/Pages 2 0 R/AcroForm<</Fields[]/XFA 4 0 R>>>>
        endobj
        2 0 obj
        <</Type/Pages/Kids[3 0 R]/Count 1>>
        endobj
        3 0 obj
        <</Type/Page/Parent 2 0 R/MediaBox[0 0 200 200]>>
        endobj
        4 0 obj
        <</Length @LENGTH@>>stream
        @FORM@
        endstream
        endobj
        trailer<</Size 5/Root 1 0 R>>
        %%EOF
        """;

    private static final String CRAFTED_FORM = """
        <?xml version="1.0"?><!DOCTYPE x [<!ENTITY e SYSTEM "@URI@">]>
        <xdp:xdp xmlns:xdp="http://ns.adobe.com/xdp/">
        <template xmlns="http://www.xfa.org/schema/xfa-template/3.0/"><subform name="f"><field name="n"/></subform></template>
        <xfa:datasets xmlns:xfa="http://www.xfa.org/schema/xfa-data/1.0/">
        <xfa:data><f><n>VALUE &e;</n></f></xfa:data></xfa:datasets></xdp:xdp>""";

    @TempDir
    private Path directory;

    private final TextReader target = new TikaTool();

    @ParameterizedTest
    @ValueSource(strings = {"sample.txt", "sample.rtf", "sample.pdf", "sample.doc", "sample.docx", "sample.odt", "sample.epub"})
    public void testRead(final String file) {
        assertEquals(TEXT, readNormalised(file), "Lines from file");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
        windows-1250 | Dziewczyna poszła do sklepu, żeby kupić świeży chleb i masło.
        windows-1254 | Çocuk okula gitti ve öğretmen ona güzel bir kitap verdi.
        windows-1251 | Мальчик пошёл в школу рано утром. Девочка читала книгу.
        windows-1253 | Το παιδί πήγε στο σχολείο νωρίς το πρωί και διάβασε ένα βιβλίο.
        """)
    public void testEncoding(final String charset, final String text) throws IOException {
        Path file = directory.resolve("encoded.txt");

        Files.writeString(file, text, Charset.forName(charset));

        assertEquals(text, target.read(file).trim());
    }

    @Test
    public void testEmbeddedFileName() {
        assertEquals("%s Contents".formatted(TEXT), readNormalised("embedded.epub"));
    }

    @Test
    public void testExternalEntity() throws IOException {
        Path secret = directory.resolve("secret.txt");
        Path file = directory.resolve("crafted.pdf");

        Files.writeString(secret, "CANARY");
        Files.writeString(file, craftedPdf(secret));

        assertEquals("n: VALUE", target.read(file).trim());
    }

    private String craftedPdf(final Path entity) {
        String form = CRAFTED_FORM.replace("@URI@", entity.toUri().toString());

        return CRAFTED_PDF
            .replace("@LENGTH@", String.valueOf(form.length()))
            .replace("@FORM@", form);
    }

    private String readNormalised(final String file) {
        String raw = target.read(resourcePath(file));

        return SPACE_PATTERN.matcher(raw).replaceAll(" ").trim();
    }
}
