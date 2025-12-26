package academy.parsing;

import academy.models.LogEntry;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NginxLogParser {
    private static final Logger LOGGER = Logger.getLogger(NginxLogParser.class.getName());

    private static final Pattern LOG_PATTERN =
            Pattern.compile("^(?<remoteAddr>\\S+)\\s+-\\s+(?<remoteUser>\\S+)\\s+" + "\\[(?<timeLocal>[^]]+)]\\s+"
                    + "\"(?<method>\\S+)\\s+(?<resource>\\S+)(?:\\s+(?<protocol>\\S+))?\"\\s+"
                    + "(?<status>\\d{3})\\s+"
                    + "(?<bodyBytesSent>\\d+)\\s+"
                    + "\"(?<referer>[^\"]*)\"\\s+"
                    + "\"(?<userAgent>[^\"]*)\"$");

    public Optional<LogEntry> parse(String log) {
        if (log == null || log.isBlank()) {
            LOGGER.warning("empty or null log line");
            return Optional.empty();
        }
        Matcher matcher = LOG_PATTERN.matcher(log);
        if (!matcher.matches()) {
            LOGGER.warning("invalid log line");
            return Optional.empty();
        }
        return LogEntryFactory.fromNginxMatcher(matcher);
    }
}
