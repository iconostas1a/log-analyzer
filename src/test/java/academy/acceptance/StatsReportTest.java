package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class StatsReportTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() throws IOException {
        Path inputFile = tempDir.resolve("test.log");
        String logContent =
                """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            217.168.17.5 - - [17/May/2015:08:05:34 +0000] "GET /downloads/product_1 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
            """;
        Files.writeString(inputFile, logContent);
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode =
                cmd.execute("--path", inputFile.toString(), "--format", "json", "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        assertTrue(content.contains("{"));
        assertTrue(content.contains("}"));
        assertTrue(content.contains("totalRequestsCount"));
        assertTrue(content.contains("files"));
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws IOException {
        Path inputFile = tempDir.resolve("test.log");
        String logContent =
                """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            217.168.17.5 - - [17/May/2015:08:05:34 +0000] "GET /downloads/product_1 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
            """;
        Files.writeString(inputFile, logContent);
        Path outputFile = tempDir.resolve("output.md");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode =
                cmd.execute("--path", inputFile.toString(), "--format", "markdown", "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        assertTrue(content.contains("####"));
        assertTrue(content.contains("|"));
        assertTrue(content.contains("Количество запросов"));
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() throws IOException {
        Path inputFile = tempDir.resolve("test.log");
        String logContent =
                """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            217.168.17.5 - - [17/May/2015:08:05:34 +0000] "GET /downloads/product_1 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
            """;
        Files.writeString(inputFile, logContent);
        Path outputFile = tempDir.resolve("output.ad");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode =
                cmd.execute("--path", inputFile.toString(), "--format", "adoc", "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        assertTrue(content.contains("=="));
        assertTrue(content.contains("|==="));
        assertTrue(content.contains("Количество запросов"));
    }
}
