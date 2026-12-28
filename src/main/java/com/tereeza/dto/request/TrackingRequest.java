package com.tereeza.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrackingRequest(@NotBlank @Size(max = 40) String code) {
}
