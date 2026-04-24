package com.mindloop.campus.dto;

import com.mindloop.campus.enums.RoleName;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 6, max = 120) String password,
        @NotNull RoleName role,
        @Size(max = 120) String program,
        @Min(1) @Max(12) Integer semester,
        @Size(max = 120) String specialty
) {
}
