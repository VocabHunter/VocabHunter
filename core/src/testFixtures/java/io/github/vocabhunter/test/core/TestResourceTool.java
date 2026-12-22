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

    public static Path resourcePath(final String name) {
        URL resource = TestResourceTool.class.getResource("/" + name);

        try {
            return Path.of(resource.toURI());
        } catch (final URISyntaxException e) {
            String message = "Test resource %s has no valid URI".formatted(name);

            throw new IllegalArgumentException(message, e);
        }
    }

    public static Path copyResource(final Path directory, final String name) throws IOException {
        Path copy = directory.resolve(name);

        Files.copy(resourcePath(name), copy, StandardCopyOption.REPLACE_EXISTING);

        return copy;
    }
}
