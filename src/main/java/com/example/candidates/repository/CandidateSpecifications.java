package com.example.candidates.repository;

import com.example.candidates.model.Candidate;
import com.example.candidates.model.CandidateStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CandidateSpecifications {
    private CandidateSpecifications() {}

    public static Specification<Candidate> matching(
            String query, String location, String skill, CandidateStatus status,
            Integer minExperience, Integer maxExperience) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> filters = new ArrayList<>();
            if (hasText(query)) {
                String pattern = containsPattern(query);
                filters.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern, '!'),
                        cb.like(cb.lower(root.get("email")), pattern, '!'),
                        cb.like(cb.lower(root.get("skills")), pattern, '!')));
            }
            if (hasText(location)) {
                filters.add(cb.equal(cb.lower(root.get("location")), normalized(location)));
            }
            if (hasText(skill)) {
                filters.add(cb.like(cb.lower(root.get("skills")), containsPattern(skill), '!'));
            }
            if (status != null) {
                filters.add(cb.equal(root.get("status"), status));
            }
            if (minExperience != null) {
                filters.add(cb.greaterThanOrEqualTo(root.<Integer>get("experienceYears"), minExperience));
            }
            if (maxExperience != null) {
                filters.add(cb.lessThanOrEqualTo(root.<Integer>get("experienceYears"), maxExperience));
            }
            return cb.and(filters.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String normalized(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }

    // Treat SQL LIKE metacharacters as literal user input.
    private static String containsPattern(String value) {
        return "%" + normalized(value).replace("!", "!!")
                .replace("%", "!%").replace("_", "!_") + "%";
    }
}
