package academy.reader;

import java.io.IOException;
import java.util.stream.Stream;

public interface LogReader {
    Stream<String> readLogs() throws IOException;

    String getFileName();
}
