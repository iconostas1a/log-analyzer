package academy.reader;

import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.Stream;

public interface LogReader {
    Stream<String> readLogs() throws IOException;

    String getFileName();
}
