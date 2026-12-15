package com.devconnect.DevConnect;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end checks over the real HTTP layer, the service layer and JPA, against an in-memory H2
 * database. These mirror the lab's "verify before submission" list so the same checks run on every
 * build rather than only by hand in Postman.
 *
 * <p>Each test is transactional and rolls back, so tests do not see one another's rows.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DevConnectApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ─── Developer module ─────────────────────────────────────────────────

    @Test
    void createsAndRetrievesADeveloper() throws Exception {
        long id = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\",\"Spring\"]");

        mockMvc.perform(get("/api/v1/developers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.skills.length()").value(2))
                // Server-controlled and never accepted from the client.
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.projects").isArray());
    }

    @Test
    void listsDevelopersAsSummaries() throws Exception {
        createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                // The summary contract carries no projects and no phone number.
                .andExpect(jsonPath("$[0].projects").doesNotExist())
                .andExpect(jsonPath("$[0].phoneNumber").doesNotExist());
    }

    @Test
    void rejectsADuplicateEmailWithConflict() throws Exception {
        createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Someone Else","email":"asha@example.com","phoneNumber":"+91-9000000099"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void fullUpdateReplacesEveryClientSettableField() throws Exception {
        long id = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\",\"Spring\"]");

        mockMvc.perform(put("/api/v1/developers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha R.","email":"asha.r@example.com","phoneNumber":"+91-9000000002",
                                 "city":"Pune","skills":["Go"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.name").value("Asha R."))
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.skills.length()").value(1))
                .andExpect(jsonPath("$.skills[0]").value("Go"))
                // Omitted from the body, so a full replace clears it.
                .andExpect(jsonPath("$.bio").doesNotExist());
    }

    @Test
    void partialUpdateLeavesOmittedFieldsUnchanged() throws Exception {
        long id = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\",\"Spring\"]");

        mockMvc.perform(patch("/api/v1/developers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"city":"Bengaluru"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Bengaluru"))
                // Everything not named in the PATCH body survives untouched.
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.phoneNumber").value("+91-9000000001"))
                .andExpect(jsonPath("$.skills.length()").value(2));
    }

    @Test
    void searchesDevelopersBySkillIgnoringCase() throws Exception {
        createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\",\"Spring\"]");

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Asha Rao"));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "COBOL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void answersNotFoundForAnUnknownDeveloper() throws Exception {
        mockMvc.perform(get("/api/v1/developers/{id}", 999_999))
                .andExpect(status().isNotFound());
    }

    // ─── Project module ───────────────────────────────────────────────────

    @Test
    void createsAProjectAgainstAnExistingDeveloper() throws Exception {
        long developerId = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");
        long projectId = createProject(developerId, "Payments API", "[\"Java\",\"Spring Boot\"]");

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Payments API"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                // The owner is a bounded summary, so the response does not recurse.
                .andExpect(jsonPath("$.developer.id").value((int) developerId))
                .andExpect(jsonPath("$.developer.projects").doesNotExist());
    }

    @Test
    void rejectsAProjectForAnUnknownDeveloper() throws Exception {
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Orphan","developerId":999999}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsADuplicateTitleForTheSameDeveloper() throws Exception {
        long developerId = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");
        createProject(developerId, "Payments API", "[\"Java\"]");

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"payments api","developerId":%d}
                                """.formatted(developerId)))
                .andExpect(status().isConflict());
    }

    @Test
    void partialUpdateOnAProjectLeavesOmittedFieldsUnchanged() throws Exception {
        long developerId = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");
        long projectId = createProject(developerId, "Payments API", "[\"Java\",\"Spring Boot\"]");

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"COMPLETED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.title").value("Payments API"))
                .andExpect(jsonPath("$.techStack.length()").value(2))
                .andExpect(jsonPath("$.developer.id").value((int) developerId));
    }

    @Test
    void searchesProjectsByTechStackIgnoringCase() throws Exception {
        long developerId = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");
        createProject(developerId, "Payments API", "[\"Java\",\"Spring Boot\"]");

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "spring boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Fortran"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ─── Relationship ─────────────────────────────────────────────────────

    @Test
    void listsProjectsForADeveloper() throws Exception {
        long developerId = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");
        createProject(developerId, "Payments API", "[\"Java\"]");
        createProject(developerId, "Reporting Service", "[\"Java\"]");

        mockMvc.perform(get("/api/v1/developers/{id}/projects", developerId))
                .andExpect(status().isOk())
                // Two projects, each listed once despite the join into the tech-stack collection.
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].developerId").value((int) developerId));
    }

    @Test
    void answersNotFoundForProjectsOfAnUnknownDeveloper() throws Exception {
        mockMvc.perform(get("/api/v1/developers/{id}/projects", 999_999))
                .andExpect(status().isNotFound());
    }

    @Test
    void developerResponseCarriesItsProjectsAsSummaries() throws Exception {
        long developerId = createDeveloper("Asha Rao", "asha@example.com", "+91-9000000001", "[\"Java\"]");
        createProject(developerId, "Payments API", "[\"Java\"]");

        mockMvc.perform(get("/api/v1/developers/{id}", developerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects.length()").value(1))
                .andExpect(jsonPath("$.projects[0].title").value("Payments API"))
                // A summary stops here: no nested developer, so no recursive graph.
                .andExpect(jsonPath("$.projects[0].developer").doesNotExist())
                .andExpect(jsonPath("$.projects[0].developerId").value((int) developerId));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────

    private long createDeveloper(String name, String email, String phone, String skillsJson) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","email":"%s","phoneNumber":"%s","bio":"Backend developer",
                                 "city":"Mumbai","skills":%s,"yearsOfExperience":5.0}
                                """.formatted(name, email, phone, skillsJson)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.get("id").asLong()).isPositive();
        return body.get("id").asLong();
    }

    private long createProject(long developerId, String title, String techStackJson) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","description":"A service","techStack":%s,
                                 "status":"IN_PROGRESS","startDate":"2026-01-15","developerId":%d}
                                """.formatted(title, techStackJson, developerId)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }
}
