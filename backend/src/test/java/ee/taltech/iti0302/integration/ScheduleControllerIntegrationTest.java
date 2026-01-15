package ee.taltech.iti0302.integration;

import ee.taltech.iti0302.repository.schedule.Schedule;
import ee.taltech.iti0302.repository.schedule.ScheduleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.liquibase.change-log=classpath:/db/changelog/changelog-master-test.xml"
})
@AutoConfigureMockMvc
@Transactional
class ScheduleControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ScheduleRepository scheduleRepository;

    private Schedule schedule;

    @BeforeEach
    void setup() {
        schedule = scheduleRepository.findById(201)
                .orElseThrow(() -> new EntityNotFoundException("Schedule not found"));

        // Mock organization auth
        TestSecurityUtils.mockOrganizationAuth(schedule.getOrganizationId(), "Test Org");
    }

    @Test
    void postSchedule() throws Exception {
        String json = """
        {
            "name": "Evening Shift",
            "organizationId": 100,
            "startTime": "2026-01-15T18:00:00",
            "endTime": "2026-01-15T20:00:00"
        }
        """;

        mvc.perform(post("/api/schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void getSchedule() throws Exception {
        mvc.perform(get("/api/schedules/" + schedule.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(schedule.getId())))
                .andExpect(jsonPath("$.name", is("Morning Shift")))
                .andExpect(jsonPath("$.organizationId", is(100)));
    }

    @Test
    void updateSchedule() throws Exception {
        String json = """
        {
            "name": "Updated Shift",
            "organizationId": 100,
            "startTime": "2026-01-15T10:00:00",
            "endTime": "2026-01-15T12:00:00"
        }
        """;

        mvc.perform(patch("/api/schedules/" + schedule.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNoContent());

        Schedule updated = scheduleRepository.findById(schedule.getId()).orElseThrow();
        assert updated.getName().equals("Updated Shift");
    }

    @Test
    void getSchedulesFromOrganization() throws Exception {
        mvc.perform(get("/api/organizations/" + schedule.getOrganizationId() + "/schedules")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(201))
                .andExpect(jsonPath("$[0].name").value(schedule.getName()))
                .andExpect(jsonPath("$[0].organizationId").value(schedule.getOrganizationId()));
    }

    @Test
    void deleteSchedule() throws Exception {
        mvc.perform(delete("/api/schedules/" + schedule.getId()))
                .andExpect(status().isNoContent());

        assert(scheduleRepository.findById(schedule.getId()).isEmpty());
    }
}