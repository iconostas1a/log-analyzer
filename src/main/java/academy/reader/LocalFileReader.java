package academy.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;

public class LocalFileReader implements LogReader {

    private final Path path;

    public LocalFileReader(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("path is null");
        }
        this.path = path.toAbsolutePath().normalize();
    }

    @Override
    public Stream<String> readLogs() throws IOException {

        if (!Files.exists(path)) {
            throw new NoSuchFileException(path.toString());
        }
        if (!Files.isRegularFile(path)) {
            throw new IOException("path is not a regular file: " + path);
        }
        if (!Files.isReadable(path)) {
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
