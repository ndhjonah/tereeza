package com.tereeza.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StaffRequest(
        @NotBlank @Size(max = 20) String role,
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 20) String phone,
        @NotBlank @Size(min = 10, max = 64, message = "Use between 10 and 64 characters") String password) {
}