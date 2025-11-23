package academy.models;

import java.time.LocalDateTime;

public record LogEntry(String remoteAddr,
                       String remoteUser,
                       LocalDateTime timeLocal,
                       String method,
                       String resource,
                       String protocol,
                       int status,
                       long bodyBytesSent,
                       String referer,
                       String userAgent) {}
