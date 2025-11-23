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

public class StatsCalculationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() throws IOException {
        Path inputFile = tempDir.resolve("test.log");
        String logContent =
                """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            93.180.71.3 - - [17/May/2015:08:05:23 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)"
            217.168.17.5 - - [17/May/2015:08:05:34 +0000] "GET /downloads/product_1 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
            217.168.17.5 - - [17/May/2015:08:05:09 +0000] "GET /downloads/product_2 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
            217.168.17.5 - - [17/May/2015:08:05:02 +0000] "GET /downloads/product_2 HTTP/1.1" 404 337 "-" "Debian APT-HTTP/1.3 (0.8.10.3)"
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
        ObjectMapper mapper = new ObjectMapper();
        var result = mapper.readTree(content);

        assertEquals(5, result.get("totalRequestsCount").asInt());

        var responseCodes = result.get("responseCodes");
        assertTrue(responseCodes.isArray());
        int code304 = 0, code200 = 0, code404 = 0;
        for (var codeNode : responseCodes) {
            int code = codeNode.get("code").asInt();
            long count = codeNode.get("totalResponsesCount").asLong();
            if (code == 304) code304 = (int) count;
            if (code == 200) code200 = (int) count;
            if (code == 404) code404 = (int) count;
        }
        assertEquals(2, code304);
        assertEquals(2, code200);
        assertEquals(1, code404);

        var resources = result.get("resources");
        assertTrue(resources.isArray());
        assertEquals(2, resources.size());

        var protocols = result.get("uniqueProtocols");
        assertTrue(protocols.isArray());
        assertTrue(protocols.size() > 0);
    }
}
