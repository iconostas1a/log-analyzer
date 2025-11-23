package academy.output;

import academy.models.StatisticsResult;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class OutputWriter {
    public void write(Path outputPath, ReportOutput formatter, StatisticsResult statisticsResult) throws IOException {
        if (outputPath == null) {
            throw new IllegalArgumentException("outputPath is null");
        }
        if (formatter == null) {
            throw new IllegalArgumentException("formatter is null");
        }
        if (statisticsResult == null) {
            throw new IllegalArgumentException("statistics is null");
        }

        if (Files.exists(outputPath)) {
            throw new FileAlreadyExistsException("Output file already exists: " + outputPath);
        }
        Path dir = outputPath.getParent();
        if (dir == null) {
            dir = Path.of(".");
        }
        if (!Files.exists(dir)) {
            throw new NoSuchFileException("Output directory doesn't exist: " + dir);
        }
        if (!Files.isDirectory(dir)) {
            throw new IOException("Output parent isn't a directory: " + dir);
        }
        if (!Files.isWritable(dir)) {
            throw new IOException("Output directory isn't writable: " + dir);
        }

        String expectedExt = formatter.getExtension();
        if (expectedExt == null) {
            throw new IllegalArgumentException("formatter extension is null");
        }
        Path fileNamePath = outputPath.getFileName();
        if (fileNamePath == null) {
            throw new IllegalArgumentException("output path has no file name");
        }
        String fileName = fileNamePath.toString();
        if (!fileName.endsWith(expectedExt)) {
            throw new IllegalArgumentException("output file extension isn't supported");
        }

        String report = formatter.format(statisticsResult);
        Files.writeString(outputPath, report, StandardOpenOption.CREATE_NEW);
    }
}
