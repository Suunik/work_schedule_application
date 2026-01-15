package ee.taltech.iti0302.integration;

import ee.taltech.iti0302.repository.employee.Employee;
import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import ee.taltech.iti0302.repository.work_exemption.WorkExemption;
import ee.taltech.iti0302.repository.work_exemption.WorkExemptionRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.liquibase.change-log=classpath:/db/changelog/changelog-master-test.xml"
})
@AutoConfigureMockMvc
@Transactional
class WorkExemptionControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private WorkExemptionRepository workExemptionRepository;

    private Employee toomas;
    private final Integer exemptionId = 200;

    @BeforeEach
    void setup() {
        toomas = employeeRepository.findByUsername("ToomasTeras")
                .orElseThrow();
        TestSecurityUtils.mockEmployeeAuth(toomas.getId(), toomas.getUsername());
    }

    @AfterEach
    void cleanup() {
        TestSecurityUtils.clearAuth();
    }

    @Test
    void postWorkExemption() throws Exception {
        String json = """
            {
              "employeeId": %d,
              "startTime": "2026-01-17T10:00:00",
              "endTime": "2026-01-17T12:00:00",
              "exemptionReason": "Personal errand"
            }
            """.formatted(toomas.getId());

        mvc.perform(post("/api/work-exemptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void getEmployeeWorkExemptions() throws Exception {
        mvc.perform(get("/api/employees/" + toomas.getId() + "/work-exemptions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeId", is(toomas.getId())))
                .andExpect(jsonPath("$[0].exemptionReason", is("Doctor appointment")));
    }

    @Test
    void updateWorkExemption() throws Exception {
        String json = """
            {
              "employeeId": %d,
              "startTime": "2026-01-16T10:00:00",
              "endTime": "2026-01-16T13:00:00",
              "exemptionReason": "Updated reason"
            }
            """.formatted(toomas.getId());

        mvc.perform(patch("/api/work-exemptions/" + exemptionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNoContent());

        WorkExemption updated = workExemptionRepository.findById(exemptionId).orElseThrow();
        assert updated.getExemptionReason().equals("Updated reason");
    }

    @Test
    void deleteWorkExemption() throws Exception {
        mvc.perform(delete("/api/work-exemptions/" + exemptionId))
                .andExpect(status().isNoContent());

        assert workExemptionRepository.findById(exemptionId).isEmpty();
    }
}
