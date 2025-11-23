package academy.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class LocalFileReader implements LogReader {
    private static final Logger log = Logger.getLogger(LocalFileReader.class.getName());

    private final Path path;

    public LocalFileReader(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("path is null");
        }
        this.path = path.toAbsolutePath().normalize();

        if (!Files.exists(this.path)) {
            throw new NoSuchFileException(this.path.toString());
        }
        if (!Files.isRegularFile(this.path)) {
            throw new IllegalArgumentException("path is not a regular file: " + this.path);
        }
        if (!Files.isReadable(this.path)) {
            throw new IOException("file is not readable: " + this.path);
        }
    }

    @Override
    public Stream<String> readLogs() throws IOException {
        return Files.lines(path);
    }

    @Override
    public String getFileName() {
        return path.toString();
    }
}
