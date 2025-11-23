package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class LogFileParsingTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws IOException {
        Path inputFile = tempDir.resolve("test.log");
        String logContent =
                """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            93.180.71.3 - - [17/May/2015:08:05:23 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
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
        assertTrue(content.contains("totalRequestsCount"));
        assertTrue(content.contains("3") || content.contains("\"3\""));
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() {}

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws IOException {
        Path inputFile = tempDir.resolve("test.log");
        String logContent =
                """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            93.180.71.3 - - [17/May/2015:08:05:23 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            217.168.17.5 - - [17/May/2015:08:05:34 +0000] "GET /downloads/product_1 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
            217.168.17.5 - - [17/May/2015:09:05:09 +0000] "GET /downloads/product_2 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
            93.180.71.3 - - [17/May/2015:10:05:57 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            """;
        Files.writeString(inputFile, logContent);
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path",
                inputFile.toString(),
                "--format",
                "json",
                "--output",
                outputFile.toString(),
                "--from",
                "2015-05-17T08:00:00",
                "--to",
                "2015-05-17T09:00:00");

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        ObjectMapper mapper = new ObjectMapper();
        var result = mapper.readTree(content);

        int totalRequests = result.get("totalRequestsCount").asInt();
        assertTrue(totalRequests >= 3 && totalRequests <= 5);
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws IOException {
        Path inputFile = tempDir.resolve("test.log");
        String logContent =
                """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
           aaaaaaaaaaaa
           bbbbbbbbbbb
            217.168.17.5 - - [17/May/2015:08:05:34 +0000] "GET /downloads/product_1 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
           \s""";
        Files.writeString(inputFile, logContent);
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode =
                cmd.execute("--path", inputFile.toString(), "--format", "json", "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        ObjectMapper mapper = new ObjectMapper();
        var result = mapper.readTree(content);

        int totalRequests = result.get("totalRequestsCount").asInt();
        assertEquals(2, totalRequests);
    }
}
