package academy.output;

import academy.models.StatisticsResult;

public interface ReportOutput {
    String format(StatisticsResult statisticsResult);

    String getExtension();
}
