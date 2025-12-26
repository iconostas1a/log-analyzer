package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ArgumentValidationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void nonExistentLocalFile() {
        Path nonExistentFile = tempDir.resolve("nonexistent.txt");
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path", nonExistentFile.toString(), "--format", "json", "--output", outputFile.toString());

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void unsupportedInputFileExtension() {
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path", "http://example.com/nonexistent.log", "--format", "json", "--output", outputFile.toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void unsupportedOutputFormat(String extension) {
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path", "http://example.com/file" + extension, "--format", "json", "--output", outputFile.toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void invalidFromArgument(String from) throws IOException {
        Path inputFile = tempDir.resolve("test.txt");
        Files.createFile(inputFile);
        Files.write(
                inputFile,
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 200 100 \"-\" \"test\""
                        .getBytes());
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", inputFile.toString(), "--format", "json", "--output", outputFile.toString(), "--from", from);
        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void unsupportedOutputFormat2(String format) throws IOException {
        Path inputFile = tempDir.resolve("test.txt");
        Files.createFile(inputFile);
        Files.write(
                inputFile,
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 200 100 \"-\" \"test\""
                        .getBytes());
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode =
                cmd.execute("--path", inputFile.toString(), "--format", format, "--output", outputFile.toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void outputFileAlreadyExists(String format, String output) throws IOException {
        Path inputFile = tempDir.resolve("test.txt");
        Files.createFile(inputFile);
        Files.write(
                inputFile,
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 200 100 \"-\" \"test\""
                        .getBytes());
        Path outputFile = tempDir.resolve(output);

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode =
                cmd.execute("--path", inputFile.toString(), "--format", format, "--output", outputFile.toString());

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void outputFileAlreadyExists() throws IOException {
        Path inputFile = tempDir.resolve("test.txt");
        Files.createFile(inputFile);
        Files.write(
                inputFile,
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 200 100 \"-\" \"test\""
                        .getBytes());
        Path outputFile = tempDir.resolve("existing.json");
        Files.createFile(outputFile);
        Files.write(outputFile, "{}".getBytes());

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode =
                cmd.execute("--path", inputFile.toString(), "--format", "json", "--output", outputFile.toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void missingRequiredArgument(String argument) throws IOException {
        Path inputFile = tempDir.resolve("test.txt");
        Files.createFile(inputFile);
        Files.write(
                inputFile,
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 200 100 \"-\" \"test\""
                        .getBytes());
        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode;
        if (argument.equals("--path") || argument.equals("-p")) {
            exitCode = cmd.execute("--format", "json", "--output", outputFile.toString());
        } else if (argument.equals("--format") || argument.equals("-f")) {
            exitCode = cmd.execute("--path", inputFile.toString(), "--output", outputFile.toString());
        } else {
            exitCode = cmd.execute("--path", inputFile.toString(), "--format", "json");
        }

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void unsupportedCliArgument(String argument) throws IOException {
        Path inputFile = tempDir.resolve("test.txt");
        Files.createFile(inputFile);
        Files.write(
                inputFile,
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 200 100 \"-\" \"test\""
                        .getBytes());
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
                argument,
                "value");

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void fromGreaterThanTo() throws IOException {
        Path inputFile = tempDir.resolve("test.txt");
        Files.createFile(inputFile);
        Files.write(
                inputFile,
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 200 100 \"-\" \"test\""
                        .getBytes());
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
                "2015-05-20T10:00:00",
                "--to",
                "2015-05-17T10:00:00");

        assertEquals(2, exitCode);
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "results.txt"),
                Arguments.of("json", "results.md"),
                Arguments.of("adoc", "results.ad1"));
    }
}
