package com.tereeza.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record NoteRequest(
        @NotBlank @Size(max = 500, message = "Keep the note under 500 characters") String note) {
}
