package academy;

import academy.cli.DateBoundaryResolver;
import academy.cli.InputOptions;
import academy.cli.InputValidator;
import academy.factory.ReportOutputFactory;
import academy.models.LogEntry;
import academy.models.OutputFormat;
import academy.models.StatisticsResult;
import academy.output.OutputWriter;
import academy.output.ReportOutput;
import academy.parsing.NginxLogParser;
import academy.reader.LogReader;
import academy.reader.PathArgumentResolver;
import academy.statistics.StatisticCollector;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Callable<Integer> {

    private static final Logger LOGGER = LogManager.getLogger(Application.class);

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new Application());
        cmd.setUnmatchedArgumentsAllowed(false);
        int exitCode = cmd.execute(args);

        LOGGER.info("Application finished with exitCode={}", exitCode);
        System.exit(exitCode);
    }

    @CommandLine.Mixin
    private InputOptions options = new InputOptions();

    @Override
    public Integer call() {
        try {
            new InputValidator().validate(options);

            List<String> stringPaths = options.getPaths();
            OutputFormat format = options.getFormat();
            Path outputPath = options.getOutput();
            LocalDate from = options.getFrom() != null ? options.getFrom().toLocalDate() : null;
            LocalDate to = options.getTo() != null ? options.getTo().toLocalDate() : null;
            PathArgumentResolver resolver = new PathArgumentResolver();
            List<LogReader> readers = new ArrayList<>();

            for (String path : stringPaths) {
                readers.addAll(resolver.resolvePathArguments(path));
            }

            LocalDate firstAvailableDate = null;
            if (from == null && to != null) {
                DateBoundaryResolver dateBoundaryResolver = new DateBoundaryResolver();
                firstAvailableDate = dateBoundaryResolver.findFirstAvailableDate(readers);
            }

            NginxLogParser parser = new NginxLogParser();
            StatisticCollector statisticCollector = new StatisticCollector();
            List<String> fileNames = new ArrayList<>();

            for (LogReader reader : readers) {
                String fileName = reader.getFileName();
                fileNames.add(fileName);

                try (var logLines = reader.readLogs()) {
                    LocalDate finalFirstAvailableDate = firstAvailableDate;

                    logLines.forEach(line -> {
                        if (line == null) {
                            return;
                        }

                        Optional<LogEntry> logEntryOpt = parser.parse(line.trim());
                        if (logEntryOpt.isPresent()) {
                            LogEntry logEntry = logEntryOpt.orElseThrow();
                            LocalDate entryDate = logEntry.timeLocal().toLocalDate();

                            LocalDate effectiveFrom = (from != null) ? from : finalFirstAvailableDate;

                            if (shouldIncludeDate(entryDate, effectiveFrom, to)) {
                                statisticCollector.accept(logEntry);
                            }
                        }
                    });
                } catch (IOException e) {
                    LOGGER.error("failed to read logs from source: {}", fileName, e);
                    throw e;
                }
            }
            fileNames.sort(String::compareTo);
            StatisticsResult statisticsResult = statisticCollector.buildStatisticsResult(fileNames);
            ReportOutput reportOutput = ReportOutputFactory.getReportOutput(format);
            OutputWriter outputWriter = new OutputWriter();
            outputWriter.write(outputPath, reportOutput, statisticsResult);

            LOGGER.info("report written to {}", outputPath);
            return 0;

        } catch (IllegalArgumentException e) {
            LOGGER.error("invalid arguments: {}", e.getMessage(), e);
            return 2;
        } catch (IOException e) {
            LOGGER.error("I/O error: {}", e.getMessage(), e);
            return 2;
        } catch (Exception e) {
            LOGGER.error("unexpected error: {}", e.getMessage(), e);
            return 1;
        }
    }

    private boolean shouldIncludeDate(LocalDate entryDate, LocalDate from, LocalDate to) {
        if (from != null && to != null) {
            return !entryDate.isBefore(from) && !entryDate.isAfter(to);
        } else if (from != null) {
            return !entryDate.isBefore(from);
        } else if (to != null) {
            return !entryDate.isAfter(to);
        } else {
            return true;
        }
    }
}
