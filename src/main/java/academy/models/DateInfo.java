package academy.models;

import java.time.LocalDate;

public record DateInfo(LocalDate date,
                       String weekday,
                       int totalRequestsCountPerDate,
                       double totalRequestsPercentage) {
}
