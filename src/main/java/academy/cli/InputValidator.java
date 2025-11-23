package academy.cli;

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
        for (String p : paths) {
            if (p == null || p.isBlank()) {
                throw new IllegalArgumentException("empty path");
            }
            boolean isUrl = p.startsWith("http://") || p.startsWith("https://");

            boolean hasWildcard = p.contains("*") || p.contains("?");
            if (!isUrl) {
                if (!hasWildcard) {
                    Path file = Path.of(p);
                    if (!Files.exists(file)) {
                        throw new IllegalArgumentException("local file isn't found: " + p);
                    }
                }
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
    }

    private void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null) {
            if (!from.isBefore(to) && !from.equals(to)) {
                throw new IllegalArgumentException("--from must be < --to");
            }
        }
    }
}
