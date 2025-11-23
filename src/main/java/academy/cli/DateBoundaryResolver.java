package academy.cli;

import academy.parsing.NginxLogParser;
import academy.reader.LogReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class DateBoundaryResolver {
    private final NginxLogParser parser;

    public DateBoundaryResolver() {
        this.parser = new NginxLogParser();
    }

    public LocalDate findFirstAvailableDate(List<LogReader> readers) throws IOException {
        LocalDate firstAvailableDate = null;

        for (LogReader reader : readers) {
            try (var logLines = reader.readLogs()) {
                LocalDate minDateInFile = logLines.map(parser::parse)
                        .filter(Optional::isPresent)
                        .map(opt -> opt.orElseThrow().timeLocal().toLocalDate())
                        .min(LocalDate::compareTo)
                        .orElse(null);

                if (minDateInFile != null) {
                    if (firstAvailableDate == null || minDateInFile.isBefore(firstAvailableDate)) {
                        firstAvailableDate = minDateInFile;
                    }
                }
            }
        }

        return firstAvailableDate;
    }
}
