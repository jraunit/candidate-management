package com.example.candidates;

import com.example.candidates.dto.CandidateRequest;
import com.example.candidates.model.CandidateStatus;
import com.example.candidates.repository.CandidateRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CandidateApiIntegrationTest {
    private static final String BASE = "/api/candidates";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private CandidateRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void createsReadsUpdatesAndDeletesCandidate() throws Exception {
        long id = create("Asha Singh", "ASHA@example.com", "Noida", "Java, SQL", 2,
                CandidateStatus.APPLIED);

        mvc.perform(get(BASE + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.com"));

        mvc.perform(put(BASE + "/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(request("Asha Singh", "asha@example.com",
                                "Delhi", "Java, Spring Boot", 3, CandidateStatus.INTERVIEW))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Delhi"))
                .andExpect(jsonPath("$.status").value("INTERVIEW"));

        mvc.perform(get(BASE + "/" + id))
                .andExpect(jsonPath("$.experienceYears").value(3));

        mvc.perform(delete(BASE + "/" + id)).andExpect(status().isNoContent());
        mvc.perform(get(BASE + "/" + id)).andExpect(status().isNotFound());
        org.junit.jupiter.api.Assertions.assertFalse(repository.existsById(id));
    }

    @Test
    void searchAndFiltersAreCombinedWithAnd() throws Exception {
        create("Asha Singh", "asha@example.com", "Noida", "Java, SQL", 3, CandidateStatus.INTERVIEW);
        create("Arjun Rao", "arjun@example.com", "Noida", "Java", 1, CandidateStatus.INTERVIEW);
        create("Ravi Das", "ravi@example.com", "Delhi", "Java", 3, CandidateStatus.INTERVIEW);
        create("Riya Jain", "riya@example.com", "Noida", "Python", 3, CandidateStatus.INTERVIEW);
        create("Meera Shah", "meera@example.com", "Noida", "Java", 3, CandidateStatus.APPLIED);

        mvc.perform(get(BASE).param("q", "JAVA").param("location", "noida")
                        .param("skill", "java").param("status", "INTERVIEW")
                        .param("minExperience", "2").param("maxExperience", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Asha Singh"));
    }

    @Test
    void searchMatchesNameEmailOrSkills() throws Exception {
        create("Java Expert", "first@example.com", "Delhi", "SQL", 0, CandidateStatus.APPLIED);
        create("Second", "java@example.com", "Delhi", "Python", 0, CandidateStatus.APPLIED);
        create("Third", "third@example.com", "Delhi", "Java", 0, CandidateStatus.APPLIED);
        create("Other", "other@example.com", "Delhi", "C++", 0, CandidateStatus.APPLIED);
        mvc.perform(get(BASE).param("q", "java"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void paginationIsStable() throws Exception {
        create("First", "one@example.com", "Noida", "Java", 0, CandidateStatus.APPLIED);
        long second = create("Second", "two@example.com", "Noida", "Java", 1, CandidateStatus.APPLIED);
        create("Third", "three@example.com", "Noida", "Java", 2, CandidateStatus.APPLIED);
        mvc.perform(get(BASE).param("page", "1").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].id").value(second));
        mvc.perform(get(BASE).param("page", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void emailIsUniqueIgnoringCaseAndOnUpdate() throws Exception {
        create("Asha Singh", "asha@example.com", "Noida", "Java", 2, CandidateStatus.APPLIED);
        long second = create("Ravi Das", "ravi@example.com", "Delhi", "Java", 2, CandidateStatus.APPLIED);
        CandidateRequest duplicate = request("Someone", "ASHA@example.com", "Noida", "Java", 2,
                CandidateStatus.APPLIED);
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());
        mvc.perform(put(BASE + "/" + second).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());
        mvc.perform(get(BASE + "/" + second))
                .andExpect(jsonPath("$.email").value("ravi@example.com"));
    }

    @Test
    void rejectsMissingAndInvalidFields() throws Exception {
        String invalid = """
                {"fullName":" ", "email":"invalid", "experienceYears":-1}
                """;
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.experienceYears").exists())
                .andExpect(jsonPath("$.fieldErrors.location").exists())
                .andExpect(jsonPath("$.fieldErrors.status").exists());
    }

    @Test
    void rejectsMalformedJsonAndInvalidEnums() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(BASE).param("status", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidPaginationAndExperienceRange() throws Exception {
        mvc.perform(get(BASE).param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get(BASE).param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get(BASE).param("minExperience", "5").param("maxExperience", "2"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(BASE).param("minExperience", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get(BASE + "/0")).andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForMissingCandidateOnUpdateAndDelete() throws Exception {
        mvc.perform(put(BASE + "/999999").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(request("Test", "test@example.com",
                                "Noida", "Java", 0, CandidateStatus.APPLIED))))
                .andExpect(status().isNotFound());
        mvc.perform(delete(BASE + "/999999")).andExpect(status().isNotFound());
    }

    @Test
    void treatsLikeWildcardsAsLiterals() throws Exception {
        create("Asha", "asha@example.com", "Noida", "100% Java", 1, CandidateStatus.APPLIED);
        create("Ravi", "ravi@example.com", "Noida", "Python", 1, CandidateStatus.APPLIED);
        mvc.perform(get(BASE).param("q", "%"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Asha"));
    }

    private long create(String name, String email, String location, String skills, int years,
                        CandidateStatus status) throws Exception {
        String body = mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(request(name, email, location, skills, years, status))))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    private CandidateRequest request(String name, String email, String location, String skills,
                                     int years, CandidateStatus status) {
        return new CandidateRequest(name, email, null, location, skills, years, status);
    }
}
