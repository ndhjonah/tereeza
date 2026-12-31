package com.tereeza.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ReopenRequest(
        @NotBlank @Size(min = 5, max = 500, message = "Give a reason of 5 to 500 characters") String reason) {
}
