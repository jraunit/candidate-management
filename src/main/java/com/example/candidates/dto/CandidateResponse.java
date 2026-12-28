package com.example.candidates.dto;

import com.example.candidates.model.Candidate;
import com.example.candidates.model.CandidateStatus;

public record CandidateResponse(
        Long id, String fullName, String email, String phone, String location,
        String skills, Integer experienceYears, CandidateStatus status
) {
    public static CandidateResponse from(Candidate candidate) {
        return new CandidateResponse(candidate.getId(), candidate.getFullName(),
                candidate.getEmail(), candidate.getPhone(), candidate.getLocation(),
                candidate.getSkills(), candidate.getExperienceYears(), candidate.getStatus());
    }
}
