package academy.cli;

import academy.models.OutputFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class InputValidator {

    private static final Logger log = LogManager.getLogger(InputValidator.class);

    public void validate(InputOptions inputOptions) {

        if (inputOptions == null) {
            log.error("InputOptions is null");
            throw new IllegalArgumentException("inputOptions is null");
        }

        validatePath(inputOptions.getPaths());
        validateOutput(inputOptions.getOutput());
        validateFormatMatchesOutput(inputOptions.getFormat(), inputOptions.getOutput());
        LocalDate from = inputOptions.getFrom() != null ? inputOptions.getFrom().toLocalDate() : null;
        LocalDate to = inputOptions.getTo() != null ? inputOptions.getTo().toLocalDate() : null;
        validateDates(from, to);
    }

    private void validatePath(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            log.error("Paths is empty");
            throw new IllegalArgumentException("empty argument");
        }

        for (String p : paths) {
            if (p == null || p.isBlank()) {
                log.error("empty path");
                throw new IllegalArgumentException("empty path");
            }
        }
    }

    private void validateOutput(Path output) {
        if (output == null) {
            log.error("output is null");
            throw new IllegalArgumentException("output is null");
        }

        Path parent = output.getParent();
        if (parent == null) {
            parent = Path.of(".");
        }

        if (!Files.exists(parent)) {
            log.error("output directory doesn't exist: {}", parent);
            throw new IllegalArgumentException("output directory doesn't exist: " + parent);
        }

        if (!Files.isDirectory(parent)) {
            log.error("parent isn't a directory: {}", parent);
            throw new IllegalArgumentException("parent isn't a directory: " + parent);
        }

        if (!Files.isWritable(parent)) {
            log.error("output directory isn't writable: {}", parent);
            throw new IllegalArgumentException("output directory isn't writable: " + parent);
        }

        if (Files.exists(output)) {
            log.error("output file already exists: {}", output);
            throw new IllegalArgumentException("output file already exists: " + output);
        }

        Path fileNamePath = output.getFileName();
        if (fileNamePath == null) {
            log.error("output file name is missing: {}", output);
            throw new IllegalArgumentException("output file name is missing: " + output);
        }

        String fileName = fileNamePath.toString().toLowerCase();

        boolean supported = false;
        for (OutputFormat f : OutputFormat.values()) {
            String expectedExt = "." + f.name().toLowerCase();
            if (fileName.endsWith(expectedExt)) {
                supported = true;
                break;
            }
        }

        if (!supported) {
            log.error("output file extension isn't supported: {}", fileName);
            throw new IllegalArgumentException("output file extension isn't supported");
        }
    }

    private void validateFormatMatchesOutput(OutputFormat format, Path output) {
        if (format == null || output == null) {
            throw new IllegalArgumentException("format/output is null");
        }

        Path fileNamePath = output.getFileName();
        if (fileNamePath == null) {
            throw new IllegalArgumentException("output file name is missing: " + output);
        }

        String fileName = fileNamePath.toString().toLowerCase();
        String expectedExt = "." + format.name().toLowerCase();

        if (!fileName.endsWith(expectedExt)) {
            throw new IllegalArgumentException("output file extension doesn't match format");
        }
    }

    private void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null && !from.isBefore(to) && !from.equals(to)) {
            log.error("from={} must be < to={}", from, to);
            throw new IllegalArgumentException("--from must be < --to");
        }
    }
}
