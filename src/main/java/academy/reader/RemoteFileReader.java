package academy.reader;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RemoteFileReader implements LogReader {

    private static final Logger LOGGER = LogManager.getLogger(RemoteFileReader.class);

    private final URI uri;

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("log", "txt");
    private static final Set<String> SUPPORTED_PROTOCOLS = Set.of("http", "https");

    public RemoteFileReader(String urlString) {
        if (urlString == null) {
            LOGGER.error("urlString is null");
            throw new IllegalArgumentException("urlString is null");
        }

        URI parsedUri;
        try {
            parsedUri = new URI(urlString);
        } catch (URISyntaxException e) {
            LOGGER.error("invalid URL: {}", urlString, e);
            throw new IllegalArgumentException("invalid URL: " + urlString, e);
        }

        String scheme = parsedUri.getScheme();
        if (scheme == null || !SUPPORTED_PROTOCOLS.contains(scheme.toLowerCase())) {
            LOGGER.error("unsupported scheme '{}' for url={}", scheme, urlString);
            throw new IllegalArgumentException("only http and https URL are supported: " + urlString);
        }

        String path = parsedUri.getPath();
        String ext = extractExtension(path);
        if (!SUPPORTED_EXTENSIONS.contains(ext)) {
            LOGGER.error("unsupported extension '{}' ", ext);
            throw new IllegalArgumentException("unsupported file extension: " + ext);
        }

        this.uri = parsedUri;
    }

    @Override
    public String getFileName() {
        return uri.toString();
    }

    private static String extractExtension(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        int dotIndex = path.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == path.length() - 1) {
            return "";
        }
        return path.substring(dotIndex + 1).toLowerCase();
    }

    @Override
    public Stream<String> readLogs() throws IOException {
        HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();

        HttpResponse<InputStream> response;
        try {
            HttpClient httpClient = HttpClient.newHttpClient();
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("interrupted while requesting log: {}", uri, e);
            throw new IOException("interrupted while requesting log: " + uri, e);
        } catch (IOException e) {
            LOGGER.error("I/O error while requesting remote log: {}", uri, e);
            throw e;
        }

        int status = response.statusCode();

        if (status == 404) {
            LOGGER.error("remote log not found (HTTP 404): {}", uri);
            throw new FileNotFoundException("remote log not found (HTTP 404): " + uri);
        }

        if (status < 200 || status >= 300) {
            LOGGER.error("unexpected HTTP status {}", status);
            throw new IOException("unexpected HTTP status " + status);
        }

        InputStream bodyStream = response.body();
        BufferedReader reader = new BufferedReader(new InputStreamReader(bodyStream, StandardCharsets.UTF_8));

        Stream<String> baseStream = reader.lines();

        return baseStream.onClose(() -> {
            try {
                reader.close();
            } catch (IOException e) {
                LOGGER.warn("failed to close BufferedReader for uri={}", uri, e);
            }
            try {
                bodyStream.close();
            } catch (IOException e) {
                LOGGER.warn("failed to close InputStream for uri={}", uri, e);
            }
        });
    }
}
