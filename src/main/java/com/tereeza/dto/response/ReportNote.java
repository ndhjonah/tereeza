package com.tereeza.dto.response;

import java.time.Instant;

public record ReportNote(String landmark, String note, Instant reportedAt) {

}
