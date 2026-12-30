package com.tereeza.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AssignRequest(@NotNull Long technicianId, @NotNull LocalDate targetDate) {
}
