package com.example.candidates.dto;

import com.example.candidates.model.CandidateStatus;
import jakarta.validation.constraints.*;

public record CandidateRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 25) @Pattern(regexp = "^[+0-9() .-]*$",
                message = "must contain only phone number characters") String phone,
        @NotBlank @Size(max = 100) String location,
        @NotBlank @Size(max = 500) String skills,
        @NotNull @Min(0) @Max(60) Integer experienceYears,
        @NotNull CandidateStatus status
) {}
