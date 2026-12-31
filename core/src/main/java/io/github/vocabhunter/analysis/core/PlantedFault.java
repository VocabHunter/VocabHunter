package io.github.vocabhunter.analysis.core;

import java.util.List;

public record PlantedFault(String name, List<String> values) {
    public String text() {
        return String.format("%s", name);
    }
}
