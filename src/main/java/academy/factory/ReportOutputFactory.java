package academy.factory;

import academy.output.AdocReportFormat;
import academy.output.JsonReportOutput;
import academy.output.MarkdownReportOutput;
import academy.output.ReportOutput;

public class ReportOutputFactory {
    public static ReportOutput getReportOutput(String format) {
        return switch (format.toLowerCase()) {
            case "json" -> new JsonReportOutput();
            case "markdown" -> new MarkdownReportOutput();
            case "adoc" -> new AdocReportFormat();
            default -> throw new IllegalArgumentException("unknown format: " + format);
        };
    }
}
