package ee.taltech.iti0302.integration;

import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequest;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequestRepository;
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
class EmployeeOrganizationRequestControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeOrganizationRequestRepository requestRepository;

    @BeforeEach
    void setup() {
        // Mock authentication for employee 102 (UudoTrepp)
        TestSecurityUtils.mockEmployeeAuth(102, "UudoTrepp");
    }

    @Test
    void getRequestsByEmployeeIdReturnsRequests() throws Exception {

        mvc.perform(get("/api/employee-organization-request/employees/102"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeId", is(102)))
                .andExpect(jsonPath("$[0].status", is("rejected")));
    }

    @Test
    void createRequestSuccessfully() throws Exception {
        TestSecurityUtils.mockOrganizationAuth(102, "Test Org");
        String json = """
        {
            "employeeUsername": "UudoTrepp",
            "organizationId": 102
        }
        """;

        mvc.perform(post("/api/employee-organization-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        EmployeeOrganizationRequest saved = requestRepository.findByEmployeeIdAndOrganizationId(102, 102);
        assert saved != null;
        assert saved.getStatus().equals("pending");
    }

    @Test
    void updateStatusSuccessfully() throws Exception {
        // Prepare a request in DB
        EmployeeOrganizationRequest request = new EmployeeOrganizationRequest();
        request.setEmployeeId(102);
        request.setOrganizationId(100);
        request.setStatus("pending");
        requestRepository.save(request);

        String json = """
        {
            "id": %d,
            "newStatus": "approved"
        }
        """.formatted(request.getId());

        mvc.perform(patch("/api/employee-organization-request/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        EmployeeOrganizationRequest updated = requestRepository.findById(request.getId()).orElseThrow();
        assert updated.getStatus().equals("approved");
    }
}
