package ee.taltech.iti0302.integration;

import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    // Get employee by ID
    @Test
    void getEmployee_ReturnsEmployee() throws Exception {
        mvc.perform(get("/api/employees/1").with(user("johndoe").roles("employee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("John Doe")));
    }

    // Get all employees
    @Test
    void getEmployees_ReturnsAllEmployees() throws Exception {
        mvc.perform(get("/api/employees").with(user("johndoe").roles("employee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name", is("John Doe")))
                .andExpect(jsonPath("$[1].name", is("Jane Smith")));
    }

    // Create employee
    @Test
    void createEmployee_ReturnsCreated() throws Exception {
        String json = """
                {
                  "username": "alice",
                  "password": "Password123",
                  "name": "Alice Smith"
                }
                """;

        mvc.perform(post("/api/employees/public")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assert(employeeRepository.findByUsername("alice").isPresent());
    }

    // Delete employee
    @Test
    void deleteEmployee_ReturnsNoContent() throws Exception {
        mvc.perform(delete("/api/employees/1").with(user("johndoe").roles("employee")))
                .andExpect(status().isNoContent());
    }

    // Update employee
    @Test
    void updateEmployee_ReturnsNoContent() throws Exception {
        String json = """
                {
                  "name": "Johnny Doe"
                }
                """;

        mvc.perform(patch("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user("johndoe").roles("employee")))
                .andExpect(status().isNoContent());
    }

    // Get current employee
    @Test
    void getCurrentEmployee_ReturnsLoggedInEmployee() throws Exception {
        mvc.perform(get("/api/employees/me").with(user("johndoe").roles("employee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("John Doe")));
    }

    // Login
    @Test
    void login_ReturnsToken() throws Exception {
        String json = """
                {
                  "username": "johndoe",
                  "password": "Password123"
                }
                """;

        mvc.perform(post("/api/employees/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    // Update organization ID
    @Test
    void updateEmployeeOrganizationId_ReturnsNoContent() throws Exception {
        String json = """
                {
                  "organizationId": 2
                }
                """;

        mvc.perform(patch("/api/employees/1/organization-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user("johndoe").roles("employee")))
                .andExpect(status().isNoContent());
    }

    // Get work exemptions
    @Test
    void getEmployeeWorkExemptions_ReturnsExemptions() throws Exception {
        mvc.perform(get("/api/employees/1/work-exemptions").with(user("johndoe").roles("employee")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reason", is("Medical leave")));
    }
}
