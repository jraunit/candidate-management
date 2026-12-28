package com.example.candidates.service;

import com.example.candidates.dto.*;
import com.example.candidates.exception.*;
import com.example.candidates.model.*;
import com.example.candidates.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CandidateService {
    private static final Logger log = LoggerFactory.getLogger(CandidateService.class);
    private final CandidateRepository repository;

    public CandidateService(CandidateRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CandidateResponse create(CandidateRequest request) {
        String email = normalizeEmail(request.email());
        if (repository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }
        Candidate candidate = new Candidate(request.fullName().strip(), email,
                normalizePhone(request.phone()), request.location().strip(),
                request.skills().strip(), request.experienceYears(), request.status());
        Candidate saved = repository.save(candidate);
        return CandidateResponse.from(saved);
    }

    public CandidateResponse get(Long id) {
        return CandidateResponse.from(findCandidate(id));
    }

    @Transactional
    public CandidateResponse update(Long id, CandidateRequest request) {

        Candidate candidate = findCandidate(id);

        String email = normalizeEmail(request.email());

        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateEmailException();
        }

        candidate.setFullName(request.fullName().strip());
        candidate.setEmail(email);
        candidate.setPhone(normalizePhone(request.phone()));
        candidate.setLocation(request.location().strip());
        candidate.setSkills(request.skills().strip());
        candidate.setExperienceYears(request.experienceYears());
        candidate.setStatus(request.status());

        Candidate saved = repository.save(candidate);
        return CandidateResponse.from(saved);
    }

    @Transactional
    public void delete(Long id) {

        Candidate candidate = findCandidate(id);

        repository.delete(candidate);

    }

    public PageResponse<CandidateResponse> search(
            String query, String location, String skill, CandidateStatus status,
            Integer minExperience, Integer maxExperience, int page, int size) {
        if (minExperience != null && maxExperience != null && minExperience > maxExperience) {
            throw new InvalidFilterException("minExperience must not exceed maxExperience.");
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new InvalidFilterException("Requested page offset is too large.");
        }
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return PageResponse.from(repository.findAll(
                CandidateSpecifications.matching(query, location, skill, status,
                        minExperience, maxExperience), pageable).map(CandidateResponse::from));
    }

    private Candidate findCandidate(Long id) {
        return repository.findById(id).orElseThrow(() -> new CandidateNotFoundException(id));
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        return phone == null || phone.isBlank() ? null : phone.strip();
    }
}
