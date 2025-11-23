package academy.parsing;

import academy.models.LogEntry;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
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
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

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

        String remoteAddr = matcher.group("remoteAddr");
        String remoteUser = matcher.group("remoteUser");
        String timeLocal = matcher.group("timeLocal");
        String method = matcher.group("method");
        String resource = matcher.group("resource");
        String protocol = matcher.group("protocol");
        String statusString = matcher.group("status");
        String bodyBytesSentString = matcher.group("bodyBytesSent");
        String referer = matcher.group("referer");
        String userAgent = matcher.group("userAgent");

        LocalDateTime localDateTime;
        try {
            localDateTime = ZonedDateTime.parse(timeLocal, TIME_FORMATTER).toLocalDateTime();
        } catch (DateTimeParseException e) {
            try {
                DateTimeFormatter altFormatter = DateTimeFormatter.ofPattern("d/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
                localDateTime = ZonedDateTime.parse(timeLocal, altFormatter).toLocalDateTime();
            } catch (DateTimeParseException e2) {
                LOGGER.warning("invalid time local: " + timeLocal);
                return Optional.empty();
            }
        }
        int status;
        try {
            status = Integer.parseInt(statusString);
        } catch (NumberFormatException ex) {
            LOGGER.warning("invalid status local");
            return Optional.empty();
        }
        long bodyBytesSent;
        try {
            bodyBytesSent = Long.parseLong(bodyBytesSentString);
        } catch (NumberFormatException e) {
            LOGGER.warning("invalid bodyBytesSent local");
            return Optional.empty();
        }
        LogEntry logEntry = new LogEntry(
                remoteAddr,
                remoteUser,
                localDateTime,
                method,
                resource,
                protocol,
                status,
                bodyBytesSent,
                referer,
                userAgent);
        return Optional.of(logEntry);
    }
}
