package com.tereeza.dto.response;

import java.util.List;

public record CasePage(List<CaseSummary> items, Long nextCursor) {
}
