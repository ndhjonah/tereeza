package com.tereeza.dto.request;

import com.tereeza.util.PhoneNumbers;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StaffRequest(
        @NotBlank @Pattern(regexp = "^(SUPERVISOR|TECHNICIAN)$", message = "Role must be SUPERVISOR or TECHNICIAN") String role,
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = PhoneNumbers.INPUT_PATTERN,
                message = "Enter a Ugandan mobile number such as 0772123456") String phone,
        @NotBlank @Size(min = 10, max = 64, message = "Use between 10 and 64 characters") String password) {
}
