package academy.output;

import academy.models.DateInfo;
import academy.models.ResourceInfo;
import academy.models.StatisticsResult;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdocReportFormat implements ReportOutput {

    private static final Logger LOGGER = LogManager.getLogger(AdocReportFormat.class);

    @Override
    public String format(StatisticsResult statisticsResult) {

        if (statisticsResult == null) {
            LOGGER.error("statisticsResult is null");
            throw new IllegalArgumentException("statisticsResult can't be null");
        }
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append("== Общая информация\n\n");
        stringBuilder.append("[options=\"header\"]\n");
        stringBuilder.append("|===\n");
        stringBuilder.append("| Метрика | Значение\n");

        stringBuilder
                .append("| Файл(-ы) | `")
                .append(String.join("`, `", statisticsResult.files()))
                .append("`\n");

        stringBuilder
                .append("| Количество запросов | ")
                .append(statisticsResult.totalRequestsCount())
                .append("\n");

        stringBuilder
                .append("| Средний размер ответа | ")
                .append(String.format("%.2fb", statisticsResult.averageResponseSize()))
                .append("\n");

        stringBuilder
                .append("| Максимальный размер ответа | ")
                .append(String.format("%.2fb", statisticsResult.maxResponseSize()))
                .append("\n");

        stringBuilder
                .append("| 95p размера ответа | ")
                .append(String.format("%.2fb", statisticsResult.p95ResponseSize()))
                .append("\n");

        stringBuilder.append("|===\n\n");

        List<ResourceInfo> resources = statisticsResult.topResources();
        if (resources != null && !resources.isEmpty()) {
            stringBuilder.append("== Запрашиваемые ресурсы\n\n");
            stringBuilder.append("[options=\"header\"]\n");
            stringBuilder.append("|===\n");
            stringBuilder.append("| Ресурс | Количество\n");
            for (ResourceInfo r : resources) {
                stringBuilder
                        .append("| `")
                        .append(r.resource())
                        .append("` | ")
                        .append(r.totalRequestsCount())
                        .append("\n");
            }
            stringBuilder.append("|===\n\n");
        }

        Map<Integer, Long> codes = statisticsResult.responseCodeCounts();
        if (codes != null && !codes.isEmpty()) {
            stringBuilder.append("== Коды ответа\n\n");
            stringBuilder.append("[options=\"header\"]\n");
            stringBuilder.append("|===\n");
            stringBuilder.append("| Код | Количество\n");
            for (Map.Entry<Integer, Long> e : codes.entrySet()) {
                stringBuilder
                        .append("| ")
                        .append(e.getKey())
                        .append(" | ")
                        .append(e.getValue())
                        .append("\n");
            }
            stringBuilder.append("|===\n\n");
        }
        List<DateInfo> dates = statisticsResult.requestsPerDate();
        if (dates != null && !dates.isEmpty()) {
            stringBuilder.append("== Распределение запросов по датам\n\n");
            stringBuilder.append("[options=\"header\"]\n");
            stringBuilder.append("|===\n");
            stringBuilder.append("| Дата | День недели | Кол-во | % от общего\n");

            for (DateInfo d : dates) {
                stringBuilder
                        .append("| ")
                        .append(d.date())
                        .append(" | ")
                        .append(d.weekday())
                        .append(" | ")
                        .append(d.totalRequestsCountPerDate())
                        .append(" | ")
                        .append(String.format("%.2f", d.totalRequestsPercentage()))
                        .append("\n");
            }

            stringBuilder.append("|===\n\n");
        }

        Set<String> protocols = statisticsResult.uniqueProtocols();
        if (protocols != null && !protocols.isEmpty()) {
            stringBuilder.append("== Уникальные протоколы\n\n");
            for (String proto : protocols) {
                stringBuilder.append("* `").append(proto).append("`\n");
            }
            stringBuilder.append("\n");
        }

        String result = stringBuilder.toString();
        LOGGER.info("AsciiDoc report created");
        return result;
    }

    public String getExtension() {
        return ".ad";
    }
}
