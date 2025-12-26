package academy.factory;

import academy.models.OutputFormat;
import academy.output.AdocReportFormat;
import academy.output.JsonReportOutput;
import academy.output.MarkdownReportOutput;
import academy.output.ReportOutput;

public final class ReportOutputFactory {

    private ReportOutputFactory() {}

    public static ReportOutput getReportOutput(OutputFormat format) {
        if (format == null) {
            throw new IllegalArgumentException("format is null");
        }

        return switch (format) {
            case MD -> new MarkdownReportOutput();
            case JSON -> new JsonReportOutput();
            case AD -> new AdocReportFormat();
        };
    }
}
