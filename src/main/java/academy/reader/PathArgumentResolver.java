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
        List<LogReader> logReaders = new ArrayList<>();
        if (path == null) {
            throw new IllegalArgumentException("path is null");
        }
        if (isUri(path)) {
            logReaders.add(new RemoteFileReader(path));
            return logReaders;
        } else {
            logReaders.addAll(resolveLocal(path));
        }
        return logReaders;
    }

    public boolean isUri(String urlString) {
        try {
            URI uri = new URI(urlString);
            String scheme = uri.getScheme();
            return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private List<LogReader> resolveLocal(String path) throws IOException {
        Path parentPath = extractParent(path).toAbsolutePath().normalize();
        String fileNamePattern = extractFileNamePattern(path);
        List<LogReader> logReaders = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(parentPath, fileNamePattern)) {
            for (Path entry : stream) {
                if (Files.isRegularFile(entry)) {
                    Path absoluteEntry = entry.isAbsolute()
                            ? entry.normalize()
                            : parentPath.resolve(entry).normalize();
                    logReaders.add(new LocalFileReader(absoluteEntry));
                }
            }
        }
        if (logReaders.isEmpty()) {
            throw new NoSuchFileException("no files match pattern");
        }

        return logReaders;
    }

    private String extractFileNamePattern(String pattern) {
        int slashIndex = pattern.lastIndexOf('/');
        if (slashIndex == -1) {
            return pattern;
        }
        return pattern.substring(slashIndex + 1);
    }

    private Path extractParent(String pattern) {
        int slashIndex = pattern.lastIndexOf('/');
        if (slashIndex == -1) {
            return Path.of(".");
        }
        return Path.of(pattern.substring(0, slashIndex));
    }
}
