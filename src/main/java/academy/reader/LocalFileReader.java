package academy.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LocalFileReader implements LogReader {

    private static final Logger LOGGER = LogManager.getLogger(LocalFileReader.class);

    private final Path path;

    public LocalFileReader(Path path) {
        if (path == null) {
            LOGGER.error("path is null");
            throw new IllegalArgumentException("path is null");
        }
        this.path = path.toAbsolutePath().normalize();
    }

    @Override
    public Stream<String> readLogs() throws IOException {
        LOGGER.info("reading logs from local file: {}", path);

        if (!Files.exists(path)) {
            LOGGER.error("file doesn't exist: {}", path);
            throw new NoSuchFileException(path.toString());
        }
        if (!Files.isRegularFile(path)) {
            LOGGER.error("path is not a regular file: {}", path);
            throw new IOException("path is not a regular file: " + path);
        }
        if (!Files.isReadable(path)) {
            LOGGER.error("file is not readable: {}", path);
            throw new IOException("file is not readable: " + path);
        }
        return Files.lines(path);
    }

    @Override
    public String getFileName() {
        Path fileName = path.getFileName();
        return Objects.requireNonNullElse(fileName, path).toString();
    }
}
