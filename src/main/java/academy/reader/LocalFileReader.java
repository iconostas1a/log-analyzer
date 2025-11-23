package academy.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.stream.Stream;

public class LocalFileReader implements LogReader {

    private final Path path;

    public LocalFileReader(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("path is null");
        }
        Path normalizedPath = path.toAbsolutePath().normalize();

        if (!Files.exists(normalizedPath)) {
            throw new NoSuchFileException(normalizedPath.toString());
        }
        if (!Files.isRegularFile(normalizedPath)) {
            throw new IllegalArgumentException("path is not a regular file: " + normalizedPath);
        }
        if (!Files.isReadable(normalizedPath)) {
            throw new IOException("file is not readable: " + normalizedPath);
        }
        
        this.path = normalizedPath;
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
