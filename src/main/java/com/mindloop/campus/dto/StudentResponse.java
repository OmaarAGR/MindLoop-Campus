package com.mindloop.campus.dto;

public record StudentResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String program,
        Integer semester,
        String academicStatus,
        boolean active
) {
}
