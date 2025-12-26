package academy.output;

import academy.models.StatisticsResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OutputWriter {

    private static final Logger log = LogManager.getLogger(OutputWriter.class);

    public void write(Path outputPath, ReportOutput formatter, StatisticsResult statisticsResult) throws IOException {
        if (outputPath == null) {
            log.error("outputPath is null");
            throw new IllegalArgumentException("outputPath is null");
        }
        if (formatter == null) {
            log.error("formatter is null");
            throw new IllegalArgumentException("formatter is null");
        }
        if (statisticsResult == null) {
            log.error("statisticsResult is null");
            throw new IllegalArgumentException("statisticsResult is null");
        }

        String report = formatter.format(statisticsResult);
        try {
            Files.writeString(outputPath, report, StandardOpenOption.CREATE_NEW);
            log.info("report is created: {}", outputPath);
        } catch (IOException e) {
            log.error("failed to write report to file: {}", outputPath, e);
            throw e;
        }
    }
}
