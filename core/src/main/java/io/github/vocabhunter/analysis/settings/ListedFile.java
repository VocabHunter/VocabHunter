package io.github.vocabhunter.analysis.settings;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.nio.file.Path;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = SessionListedFile.class, name = "SESSION"),
    @JsonSubTypes.Type(value = DocumentListedFile.class, name = "DOCUMENT"),
    @JsonSubTypes.Type(value = ExcelListedFile.class, name = "EXCEL")})
public sealed interface ListedFile permits SessionListedFile, DocumentListedFile, ExcelListedFile {
    Path file();
}
