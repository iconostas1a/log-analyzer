package academy.reader;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PathArgumentResolver {

    public List<LogReader> resolvePathArguments(String path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("path is null");
        }

        List<LogReader> result = new ArrayList<>();

        if (isUri(path)) {
            result.add(new RemoteFileReader(path));
        } else {
            result.addAll(resolveLocal(path));
        }

        return result;
    }

    private boolean isUri(String urlString) {
        try {
            URI uri = new URI(urlString);
            return "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private List<LogReader> resolveLocal(String pathPattern) throws IOException {
        if (!containsWildcard(pathPattern)) {
            Path path = Path.of(pathPattern).toAbsolutePath().normalize();
            if (!Files.exists(path)) {
                throw new NoSuchFileException("no files match pattern: " + pathPattern);
            }
            return List.of(new LocalFileReader(path));
        }

        int slashIdx = pathPattern.lastIndexOf('/');
        String dir;
        String fileNamePattern;

        if (slashIdx == -1) {
            dir = ".";
            fileNamePattern = pathPattern;
        } else {
            dir = pathPattern.substring(0, slashIdx);
            fileNamePattern = pathPattern.substring(slashIdx + 1);
        }

        Path directory = Path.of(dir).toAbsolutePath().normalize();
        List<LogReader> readers = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, fileNamePattern)) {
            for (Path entry : stream) {
                if (!Files.isRegularFile(entry)) {
                    continue;
                }

                Path absoluteEntry = entry.isAbsolute()
                        ? entry.normalize()
                        : directory.resolve(entry).normalize();

                readers.add(new LocalFileReader(absoluteEntry));
            }
        }

        if (readers.isEmpty()) {
            throw new NoSuchFileException("no files match pattern: " + pathPattern);
        }

        return readers;
    }

    private boolean containsWildcard(String path) {
        return path.contains("*") || path.contains("?") || path.contains("[") || path.contains("]");
    }
}
