package academy.cli;

import academy.models.OutputFormat;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import picocli.CommandLine;

public class InputOptions {
    @CommandLine.Option(
            names = {"--path", "-p"},
            description = "path for log files",
            required = true)
    private List<String> paths;

    @CommandLine.Option(
            names = {"--format", "-f"},
            description = "formats for file output",
            converter = OutputFormatConverter.class,
            required = true)
    private OutputFormat format;

    @CommandLine.Option(
            names = {"--output", "-o"},
            description = "path for output file",
            required = true)
    private Path output;

    @CommandLine.Option(names = "--from", required = false)
    private LocalDateTime from;

    @CommandLine.Option(names = "--to", required = false)
    private LocalDateTime to;

    public List<String> getPaths() {
        return paths;
    }

    public OutputFormat getFormat() {
        return format;
    }

    public Path getOutput() {
        return output;
    }

    public LocalDateTime getFrom() {
        return from;
    }

    public LocalDateTime getTo() {
        return to;
    }
}
