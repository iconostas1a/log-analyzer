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

public class LogEntryFactory {

    private static final Logger LOGGER = Logger.getLogger(LogEntryFactory.class.getName());

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    public static Optional<LogEntry> fromNginxMatcher(Matcher matcher) {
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

        Optional<LocalDateTime> localDateTimeOpt = parseTimeLocal(timeLocal);
        if (localDateTimeOpt.isEmpty()) {
            return Optional.empty();
        }

        Optional<Integer> statusOpt = parseInt(statusString);
        if (statusOpt.isEmpty()) {
            return Optional.empty();
        }

        Optional<Long> bodyBytesSentOpt = parseLong(bodyBytesSentString);
        if (bodyBytesSentOpt.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new LogEntry(
                remoteAddr,
                remoteUser,
                localDateTimeOpt.get(),
                method,
                resource,
                protocol,
                statusOpt.get(),
                bodyBytesSentOpt.get(),
                referer,
                userAgent));
    }

    private static Optional<LocalDateTime> parseTimeLocal(String timeLocal) {
        try {
            return Optional.of(ZonedDateTime.parse(timeLocal, TIME_FORMATTER).toLocalDateTime());
        } catch (DateTimeParseException e) {
            try {
                DateTimeFormatter altFormatter = DateTimeFormatter.ofPattern("d/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
                return Optional.of(ZonedDateTime.parse(timeLocal, altFormatter).toLocalDateTime());
            } catch (DateTimeParseException e2) {
                LOGGER.warning("invalid time local: " + timeLocal);
                return Optional.empty();
            }
        }
    }

    private static Optional<Integer> parseInt(String statusString) {
        try {
            return Optional.of(Integer.parseInt(statusString));
        } catch (NumberFormatException ex) {
            LOGGER.warning("invalid status");
            return Optional.empty();
        }
    }

    private static Optional<Long> parseLong(String bodyBytesSentString) {
        try {
            return Optional.of(Long.parseLong(bodyBytesSentString));
        } catch (NumberFormatException e) {
            LOGGER.warning("invalid bodyBytesSent");
            return Optional.empty();
        }
    }
}
