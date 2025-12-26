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
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PathArgumentResolver {

    private static final Logger LOGGER = LogManager.getLogger(PathArgumentResolver.class);

    private static final Set<String> SUPPORTED_PROTOCOLS = Set.of("http", "https");
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("log", "txt");

    public List<LogReader> resolvePathArguments(String path) throws IOException {
        if (path == null) {
            LOGGER.error("path is null");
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
            String scheme = uri.getScheme();
            return scheme != null && SUPPORTED_PROTOCOLS.contains(scheme.toLowerCase());
        } catch (URISyntaxException e) {
            LOGGER.debug("input='{}' is not a valid URI", urlString);
            return false;
        }
    }

    private List<LogReader> resolveLocal(String pathPattern) throws IOException {
        if (!containsWildcard(pathPattern)) {
            Path path = Path.of(pathPattern).toAbsolutePath().normalize();
            if (!Files.exists(path)) {
                LOGGER.error("local file does not exist: {} (pattern='{}')", path, pathPattern);
                throw new NoSuchFileException("no files match pattern: " + pathPattern);
            }

            String ext = extractExtension(
                    path.getFileName() != null ? path.getFileName().toString() : "");
            validateExtension(ext);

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

        if (!Files.exists(directory)) {
            LOGGER.error("directory does not exist: {} (from pattern='{}')", directory, pathPattern);
            throw new NoSuchFileException("no files match pattern: " + pathPattern);
        }
        if (!Files.isDirectory(directory)) {
            LOGGER.error("path is not a directory: {}", directory);
            throw new IOException("path is not a directory: " + directory);
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, fileNamePattern)) {
            for (Path entry : stream) {
                if (!Files.isRegularFile(entry)) {
                    LOGGER.debug("skip non-regular file entry: {}", entry);
                    continue;
                }

                Path absoluteEntry = entry.isAbsolute()
                        ? entry.normalize()
                        : directory.resolve(entry).normalize();

                String ext = extractExtension(
                        absoluteEntry.getFileName() != null
                                ? absoluteEntry.getFileName().toString()
                                : "");
                validateExtension(ext);

                readers.add(new LocalFileReader(absoluteEntry));
            }
        } catch (IOException e) {
            LOGGER.error("failed to scan directory '{}' with pattern '{}'", directory, fileNamePattern, e);
            throw e;
        }

        if (readers.isEmpty()) {
            LOGGER.error("no files match pattern: {}", pathPattern);
            throw new NoSuchFileException("no files match pattern: " + pathPattern);
        }

        return readers;
    }

    private static String extractExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

    private boolean containsWildcard(String path) {
        return path.contains("*") || path.contains("?") || path.contains("[") || path.contains("]");
    }

    private void validateExtension(String ext) {
        if (!SUPPORTED_EXTENSIONS.contains(ext)) {
            LOGGER.error("unsupported file extension: {}", ext);
            throw new IllegalArgumentException("unsupported file extension: " + ext);
        }
    }
}
