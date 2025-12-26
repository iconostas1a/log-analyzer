package academy.cli;

import academy.models.OutputFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class InputValidator {
    public void validate(InputOptions inputOptions) {
        validatePath(inputOptions.getPaths());
        validateOutput(inputOptions.getOutput());
        LocalDate from = inputOptions.getFrom() != null ? inputOptions.getFrom().toLocalDate() : null;
        LocalDate to = inputOptions.getTo() != null ? inputOptions.getTo().toLocalDate() : null;
        validateDates(from, to);
    }

    private void validatePath(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            throw new IllegalArgumentException("empty argument");
        }

        for (String p : paths) {
            if (p == null || p.isBlank()) {
                throw new IllegalArgumentException("empty path");
            }
        }
    }

    private void validateOutput(Path output) {
        Path parent = output.getParent();
        if (parent == null) {
            parent = Path.of(".");
        }

        if (!Files.exists(parent)) {
            throw new IllegalArgumentException("output directory doesn't exist: " + parent);
        }

        if (!Files.isDirectory(parent)) {
            throw new IllegalArgumentException("parent isn't a directory: " + parent);
        }

        if (!Files.isWritable(parent)) {
            throw new IllegalArgumentException("output directory isn't writable: " + parent);
        }

        if (Files.exists(output)) {
            throw new IllegalArgumentException("output file already exists: " + output);
        }
        String fileName = output.getFileName().toString().toLowerCase();

        boolean supported = false;
        for (OutputFormat f : OutputFormat.values()) {
            String expectedExt = "." + f.name().toLowerCase();
            if (fileName.endsWith(expectedExt)) {
                supported = true;
                break;
            }
        }

        if (!supported) {
            throw new IllegalArgumentException("output file extension isn't supported");
        }
    }

    private void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null && !from.isBefore(to) && !from.equals(to)) {
            throw new IllegalArgumentException("--from must be < --to");
        }
    }
}
