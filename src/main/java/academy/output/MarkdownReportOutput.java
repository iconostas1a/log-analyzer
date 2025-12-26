package academy.output;

import academy.models.DateInfo;
import academy.models.ResourceInfo;
import academy.models.StatisticsResult;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MarkdownReportOutput implements ReportOutput {

    private static final Logger LOGGER = LogManager.getLogger(MarkdownReportOutput.class);

    @Override
    public String format(StatisticsResult statisticsResult) {
        if (statisticsResult == null) {
            LOGGER.error("statisticsResult is null");
            throw new IllegalArgumentException("statisticsResult can't be null");
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("#### Общая информация\n\n");
        stringBuilder.append("|        Метрика        |     Значение |\n");
        stringBuilder.append("|:---------------------:|-------------:|\n");
        stringBuilder
                .append("|  Количество запросов  | ")
                .append(statisticsResult.totalRequestsCount())
                .append(" |\n");

        stringBuilder
                .append("| Средний размер ответа | ")
                .append(String.format("%.2fb", statisticsResult.averageResponseSize()))
                .append(" |\n");

        stringBuilder
                .append("| Максимальный ответ    | ")
                .append(String.format("%.2fb", statisticsResult.maxResponseSize()))
                .append(" |\n");

        stringBuilder
                .append("|  95p размера ответа   | ")
                .append(String.format("%.2fb", statisticsResult.p95ResponseSize()))
                .append(" |\n\n");

        List<ResourceInfo> resources = statisticsResult.topResources();
        if (resources != null && !resources.isEmpty()) {
            stringBuilder.append("#### Запрашиваемые ресурсы\n\n");
            stringBuilder.append("|     Ресурс      | Количество |\n");
            stringBuilder.append("|:---------------:|-----------:|\n");
            for (ResourceInfo r : resources) {
                stringBuilder
                        .append("| `")
                        .append(r.resource())
                        .append("` | ")
                        .append(r.totalRequestsCount())
                        .append(" |\n");
            }
            stringBuilder.append("\n");
        } else {
            LOGGER.info("top resources section is empty)");
        }

        Map<Integer, Long> codes = statisticsResult.responseCodeCounts();
        if (codes != null && !codes.isEmpty()) {
            stringBuilder.append("#### Коды ответа\n\n");
            stringBuilder.append("| Код | Количество |\n");
            stringBuilder.append("|:---:|-----------:|\n");
            codes.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> stringBuilder
                    .append("| ")
                    .append(e.getKey())
                    .append(" | ")
                    .append(e.getValue())
                    .append(" |\n"));
            stringBuilder.append("\n");
        } else {
            LOGGER.info("response codes section is empty");
        }
        List<DateInfo> dates = statisticsResult.requestsPerDate();
        if (dates != null && !dates.isEmpty()) {
            stringBuilder.append("#### Распределение запросов по датам\n\n");
            stringBuilder.append("|    Дата    | День недели | Кол-во запросов |   % от общего  |\n");
            stringBuilder.append("|:----------:|:-----------:|----------------:|---------------:|\n");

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
                        .append(" |\n");
            }
            stringBuilder.append("\n");
        } else {
            LOGGER.info("skip requests-per-date section (empty)");
        }

        Set<String> protocols = statisticsResult.uniqueProtocols();
        if (protocols != null && !protocols.isEmpty()) {
            stringBuilder.append("#### Уникальные протоколы\n\n");
            for (String proto : protocols) {
                stringBuilder.append("- `").append(proto).append("`\n");
            }
            stringBuilder.append("\n");
        }

        String result = stringBuilder.toString();
        LOGGER.info("Markdown report created");
        return result;
    }

    public String getExtension() {
        return ".md";
    }
}
