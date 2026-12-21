package io.github.vocabhunter.test.core;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class TestResourceTool {
    private TestResourceTool() {
        // Prevent instantiation - all methods are static
    }

    public static Path copyResource(final Path directory, final String name) throws URISyntaxException, IOException {
        URL resource = TestResourceTool.class.getResource("/" + name);
        Path original = Path.of(resource.toURI());
        Path copy = directory.resolve(name);

        Files.copy(original, copy, StandardCopyOption.REPLACE_EXISTING);

        return copy;
    }
}
