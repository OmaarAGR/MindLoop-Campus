package com.mindloop.campus.dto;

import com.mindloop.campus.enums.AcademicStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateStudentRequest(
        @Size(max = 120) String fullName,
        @Size(max = 120) String program,
        @Min(1) @Max(12) Integer semester,
        AcademicStatus academicStatus
) {
}
