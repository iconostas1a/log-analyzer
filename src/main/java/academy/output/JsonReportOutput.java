package academy.output;

import academy.models.DateInfoJson;
import academy.models.JsonOutput;
import academy.models.ResponseCodeInfo;
import academy.models.ResponseSizeInfo;
import academy.models.StatisticsResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JsonReportOutput implements ReportOutput {

    private static final Logger LOGGER = LogManager.getLogger(JsonReportOutput.class);

    private final ObjectMapper objectMapper;

    public JsonReportOutput() {
        this.objectMapper =
                new ObjectMapper().registerModule(new JavaTimeModule()).enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public String format(StatisticsResult statisticsResult) {
        if (statisticsResult == null) {
            LOGGER.error("statisticsResult is null");
            throw new IllegalArgumentException("statisticsResult can't be null");
        }
        try {
            List<String> fileNames = statisticsResult.files().stream()
                    .map(fullPath -> {
                        Path path = Path.of(fullPath);
                        return path.getFileName().toString();
                    })
                    .toList();

            ResponseSizeInfo responseSizeInfo = new ResponseSizeInfo(
                    statisticsResult.averageResponseSize(),
                    statisticsResult.maxResponseSize(),
                    statisticsResult.p95ResponseSize());
            LOGGER.debug(
                    "JSON: responseSizeInfo prepared (avg={}, max={}, p95={})",
                    responseSizeInfo.average(),
                    responseSizeInfo.max(),
                    responseSizeInfo.p95());

            List<ResponseCodeInfo> responseCodes = statisticsResult.responseCodeCounts().entrySet().stream()
                    .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                    .map(entry -> new ResponseCodeInfo(entry.getKey(), entry.getValue()))
                    .toList();

            List<DateInfoJson> requestsPerDate = statisticsResult.requestsPerDate().stream()
                    .map(dateInfo -> new DateInfoJson(
                            dateInfo.date().toString(),
                            capitalizeFirst(dateInfo.weekday()),
                            dateInfo.totalRequestsCountPerDate(),
                            dateInfo.totalRequestsPercentage()))
                    .toList();

            List<String> uniqueProtocols = new ArrayList<>(statisticsResult.uniqueProtocols());
            uniqueProtocols.sort((a, b) -> {
                if (a.equals("HTTP/1.1")) return -1;
                if (b.equals("HTTP/1.1")) return 1;
                return a.compareTo(b);
            });

            JsonOutput jsonOutput = new JsonOutput(
                    fileNames,
                    statisticsResult.totalRequestsCount(),
                    responseSizeInfo,
                    statisticsResult.topResources(),
                    responseCodes,
                    requestsPerDate,
                    uniqueProtocols);

            String json = objectMapper.writeValueAsString(jsonOutput);
            LOGGER.info("JSON report is ready");
            return json;

        } catch (JsonProcessingException e) {
            LOGGER.error("failed to make JSON report", e);
            throw new IllegalStateException("failed to serialize to json", e);
        } catch (RuntimeException e) {
            LOGGER.error("unexpected error while formatting JSON report", e);
            throw e;
        }
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    public String getExtension() {
        return ".json";
    }
}
