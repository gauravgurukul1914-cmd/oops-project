package com.campus.esports.controller;

import com.campus.esports.dto.CreateTournamentRequest;
import com.campus.esports.dto.EnrollParticipantRequest;
import com.campus.esports.dto.RecordMatchResultRequest;
import com.campus.esports.dto.RegisterSquadRequest;
import com.campus.esports.model.TournamentFormat;
import com.campus.esports.model.TournamentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void registerTempStorage(DynamicPropertyRegistry registry) {
        registry.add("app.storage.file", () -> tempDir.resolve("mockmvc-store.json").toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void dashboardAndArchitectureEndpointsReturnSeededData() throws Exception {
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTournaments", greaterThanOrEqualTo(4)))
                .andExpect(jsonPath("$.totalParticipants", greaterThanOrEqualTo(12)));

        mockMvc.perform(get("/api/architecture"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soloPlayerCount", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.squadCount", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.activeStrategies", hasSize(3)))
                .andExpect(jsonPath("$.activeGenerators", hasSize(3)));
    }

    @Test
    void fullTournamentEndToEndFlowAndErrorHandling() throws Exception {
        // 1. Create League tournament (capacity 2)
        CreateTournamentRequest createReq = new CreateTournamentRequest(
                "MockMvc League", "Rocket League", TournamentFormat.LEAGUE,
                2, 5.0, 400.0, TournamentStatus.REGISTRATION_OPEN);

        MvcResult createResult = mockMvc.perform(post("/api/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("MockMvc League"))
                .andReturn();

        String tournamentId = jsonMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asString();

        // 2. Attempting schedule with 0 participants returns 400 InsufficientParticipantsException
        mockMvc.perform(post("/api/tournaments/{id}/schedule", tournamentId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // 3. Register two squads polymorphically
        String sq1Id = registerSquad("Horizon One", "h1@campus.edu", "HRZ1");
        String sq2Id = registerSquad("Horizon Two", "h2@campus.edu", "HRZ2");
        String sq3Id = registerSquad("Horizon Three", "h3@campus.edu", "HRZ3");

        // 4. Enroll both squads
        mockMvc.perform(post("/api/tournaments/{id}/enroll", tournamentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new EnrollParticipantRequest(sq1Id))))
                .andExpect(status().isOk());

        // Duplicate enrollment -> 409 Conflict
        mockMvc.perform(post("/api/tournaments/{id}/enroll", tournamentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new EnrollParticipantRequest(sq1Id))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(post("/api/tournaments/{id}/enroll", tournamentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new EnrollParticipantRequest(sq2Id))))
                .andExpect(status().isOk());

        // Exceeding capacity -> 409 Conflict
        mockMvc.perform(post("/api/tournaments/{id}/enroll", tournamentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new EnrollParticipantRequest(sq3Id))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // 5. Generate round-robin schedule (1 match for 2 teams)
        MvcResult scheduleResult = mockMvc.perform(post("/api/tournaments/{id}/schedule", tournamentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn();

        JsonNode matchesNode = jsonMapper.readTree(scheduleResult.getResponse().getContentAsString());
        String matchId = matchesNode.get(0).get("id").asString();

        // 6. Negative score returns 400 InvalidMatchResultException
        mockMvc.perform(post("/api/matches/{id}/result", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new RecordMatchResultRequest(-2, 3, null, null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // 7. Submit valid match score and verify standings & export
        mockMvc.perform(post("/api/matches/{id}/result", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new RecordMatchResultRequest(4, 1, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/tournaments/{id}/standings", tournamentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].points").value(3))
                .andExpect(jsonPath("$[0].scoreDiff").value(3))
                .andExpect(jsonPath("$[1].points").value(0));

        mockMvc.perform(get("/api/tournaments/{id}/export", tournamentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        // 8. Missing resource returns 404
        mockMvc.perform(get("/api/tournaments/TRN-DOES-NOT-EXIST"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private String registerSquad(String name, String email, String tag) throws Exception {
        RegisterSquadRequest req = new RegisterSquadRequest(
                name, email, "CSE", tag, "Captain " + tag,
                List.of("Captain " + tag, "Player Two"), 5);
        MvcResult result = mockMvc.perform(post("/api/participants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("SQUAD"))
                .andReturn();
        return jsonMapper.readTree(result.getResponse().getContentAsString()).get("id").asString();
    }
}
