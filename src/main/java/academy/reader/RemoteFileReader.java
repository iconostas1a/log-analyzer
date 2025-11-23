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

public class RemoteFileReader implements LogReader {
    private final URI uri;
    private final HttpClient httpClient;
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("log", "txt");

    public RemoteFileReader(String urlString) {
        if (urlString == null) {
            throw new IllegalArgumentException("urlString is null");
        }
        URI parsedUri;
        try {
            parsedUri = new URI(urlString);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("invalid URL: " + urlString, e);
        }
        if (!"http".equalsIgnoreCase(parsedUri.getScheme())) {
            throw new IllegalArgumentException("only http URL are supported: " + urlString);
        }
        String path = parsedUri.getPath();
        String ext = extractExtension(path);
        if (!SUPPORTED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("unsupported file extension: " + ext);
        }

        this.uri = parsedUri;
        this.httpClient = HttpClient.newHttpClient();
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
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException | IOException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted while requesting log: " + uri, e);
        }
        int status = response.statusCode();

        if (status == 404) {
            throw new FileNotFoundException("remote log not found (HTTP 404): " + uri);
        }

        if (status < 200 || status >= 300) {
            throw new IOException("unexpected HTTP status " + status);
        }

        InputStream bodyStream = response.body();
        BufferedReader reader = new BufferedReader(new InputStreamReader(bodyStream, StandardCharsets.UTF_8));

        Stream<String> baseStream = reader.lines();

        return baseStream.onClose(() -> {
            try {
                reader.close();
            } catch (IOException ignored) {
            }
            try {
                bodyStream.close();
            } catch (IOException ignored) {
            }
        });
    }
}
