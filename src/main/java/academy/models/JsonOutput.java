package academy.models;

import java.util.List;

public record JsonOutput(List<String> files,
                        long totalRequestsCount,
                        ResponseSizeInfo responseSizeInBytes,
                        List<ResourceInfo> resources,
                        List<ResponseCodeInfo> responseCodes,
                        List<DateInfoJson> requestsPerDate,
                        List<String> uniqueProtocols) {
}

