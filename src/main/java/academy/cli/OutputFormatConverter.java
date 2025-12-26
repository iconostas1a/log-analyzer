package academy.cli;

import academy.models.OutputFormat;
import picocli.CommandLine;

public class OutputFormatConverter implements CommandLine.ITypeConverter<OutputFormat> {
    @Override
    public OutputFormat convert(String value) {
        if (value == null) {
            throw new IllegalArgumentException("format is null");
        }

        String v = value.trim().toLowerCase();

        return switch (v) {
            case "json" -> OutputFormat.JSON;
            case "md", "markdown" -> OutputFormat.MD;
            case "ad", "adoc" -> OutputFormat.AD;
            default -> throw new IllegalArgumentException("unsupported format: " + value);
        };
    }
}
