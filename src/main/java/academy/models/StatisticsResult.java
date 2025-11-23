package academy.models;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record StatisticsResult(List<String> files,
                               long totalRequestsCount,
                               long responseSizeInBytes,
                               double averageResponseSize,
                               double maxResponseSize,
                               double p95ResponseSize,
                               List<ResourceInfo> topResources,
                               Map<Integer, Long> responseCodeCounts,
                               List<DateInfo> requestsPerDate,
                               Set<String> uniqueProtocols) {
}
