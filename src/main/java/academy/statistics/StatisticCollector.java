package academy.statistics;

import academy.models.DateInfo;
import academy.models.LogEntry;
import academy.models.ResourceInfo;
import academy.models.StatisticsResult;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StatisticCollector {

    private static final Logger log = LogManager.getLogger(StatisticCollector.class);

    private long totalRequestsCount;
    private long responseSizeInBytes;
    private long maxResponseSize;
    private final Map<String, Integer> resourceCounts;
    private final Map<LocalDate, Integer> requestsPerDate;
    private final List<Long> allSizes = new ArrayList<>();
    private final Map<Integer, Integer> responseCodeCounts;
    private final Set<String> uniqueProtocols;

    public StatisticCollector() {
        totalRequestsCount = 0;
        responseSizeInBytes = 0;
        maxResponseSize = 0;
        resourceCounts = new HashMap<>();
        requestsPerDate = new HashMap<>();
        responseCodeCounts = new HashMap<>();
        uniqueProtocols = new HashSet<>();
    }

    public void accept(LogEntry logEntry) {
        totalRequestsCount++;
        long bodyBytesSent = logEntry.bodyBytesSent();
        responseSizeInBytes += bodyBytesSent;
        allSizes.add(bodyBytesSent);

        if (bodyBytesSent > maxResponseSize) {
            maxResponseSize = bodyBytesSent;
        }
        int status = logEntry.status();
        responseCodeCounts.merge(status, 1, Integer::sum);
        String resource = logEntry.resource();
        if (resource != null) {
            resourceCounts.merge(resource, 1, Integer::sum);
        } else {
            log.debug("LogEntry resource is null");
        }

        LocalDate date = logEntry.timeLocal().toLocalDate();
        requestsPerDate.merge(date, 1, Integer::sum);

        String protocol = logEntry.protocol();
        if (protocol != null) {
            uniqueProtocols.add(protocol);
        } else {
            log.debug("LogEntry protocol is null");
        }
    }

    public double getAverageSize() {
        if (totalRequestsCount == 0) {
            return 0.0;
        }
        return (double) responseSizeInBytes / (double) totalRequestsCount;
    }

    public double get95Percentile() {
        if (allSizes.isEmpty()) {
            return 0.0;
        }

        List<Long> sorted = new ArrayList<>(allSizes);
        Collections.sort(sorted);
        int n = sorted.size();

        int index = (int) Math.ceil(0.95 * n) - 1;

        if (index >= n) {
            index = n - 1;
        }
        if (index < 0) {
            index = 0;
        }

        return (double) sorted.get(index);
    }

    public List<ResourceInfo> getTopResources(int limit) {
        return resourceCounts.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .map(e -> new ResourceInfo(e.getKey(), e.getValue()))
                .toList();
    }

    public List<ResourceInfo> getTop10Resources() {
        return getTopResources(10);
    }

    public List<DateInfo> getRequestsPerDatePercent() {
        if (totalRequestsCount == 0) {
            return List.of();
        }

        return requestsPerDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    LocalDate date = e.getKey();
                    int count = e.getValue();
                    double percent = (double) count / (double) totalRequestsCount * 100.0;
                    percent = roundToTwoDecimals(percent);
                    return new DateInfo(date, date.getDayOfWeek().name(), count, percent);
                })
                .collect(Collectors.toList());
    }

    private static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public StatisticsResult buildStatisticsResult(List<String> fileNames) {
        double averageSize = roundToTwoDecimals(getAverageSize());
        double maxSize = roundToTwoDecimals((double) maxResponseSize);
        double p95 = roundToTwoDecimals(get95Percentile());

        Map<Integer, Long> responseCodeCountsMap = responseCodeCounts.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> (long) e.getValue()));

        return new StatisticsResult(
                fileNames,
                totalRequestsCount,
                responseSizeInBytes,
                averageSize,
                maxSize,
                p95,
                getTop10Resources(),
                responseCodeCountsMap,
                getRequestsPerDatePercent(),
                uniqueProtocols);
    }
}
