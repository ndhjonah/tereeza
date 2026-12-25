package com.tereeza.dto.response;

import java.time.Instant;

public record EventView(String type, String label, String detail, String actorName, Instant at) {
}
