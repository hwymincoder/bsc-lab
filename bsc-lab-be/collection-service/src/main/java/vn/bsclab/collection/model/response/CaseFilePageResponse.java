package vn.bsclab.collection.model.response;

import java.util.List;

public record CaseFilePageResponse(List<CaseFileResponse> items, int page, int size, long totalItems) {
}
