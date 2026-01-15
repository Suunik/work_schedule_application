package ee.taltech.iti0302.integration;

import ee.taltech.iti0302.repository.employee.Employee;
import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.liquibase.change-log=classpath:/db/changelog/changelog-master-test.xml"
})
@AutoConfigureMockMvc
@Transactional
class EmployeeControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    private static final String TEST_USERNAME = "ToomasTeras";

    private Employee toomas;

    @BeforeEach
    void setup() {
        toomas = employeeRepository.findByUsername(TEST_USERNAME).orElseThrow();
        TestSecurityUtils.mockEmployeeAuth(toomas.getId(), toomas.getUsername());
    }

    @AfterEach
    void cleanup() {
        TestSecurityUtils.clearAuth();
    }

    // ---------- LOGIN ----------

    @Test
    void loginReturnsToken() throws Exception {
        String json = """
        {
          "username": "ToomasTeras",
          "password": "ToomasTeras1"
        }
        """;

        mvc.perform(post("/api/employees/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    // ---------- GET EMPLOYEE ----------

    @Test
    void getEmployeeReturnsEmployee() throws Exception {
        mvc.perform(get("/api/employees/" + toomas.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(toomas.getId())))
                .andExpect(jsonPath("$.name", is("Toomas Teras")))
                .andExpect(jsonPath("$.username", is(TEST_USERNAME)));
    }

    @Test
    void getCurrentEmployeeReturnsLoggedInEmployee() throws Exception {
        mvc.perform(get("/api/employees/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(toomas.getId())))
                .andExpect(jsonPath("$.username", is(TEST_USERNAME)));
    }

    // ---------- CREATE EMPLOYEE ----------

    @Test
    void createEmployee() throws Exception {
        String json = """
        {
          "name": "New Employee",
          "username": "newuser",
          "password": "Password123",
          "organizationId": 1
        }
        """;

        mvc.perform(post("/api/employees/public")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        Optional<Employee> created = employeeRepository.findByUsername("newuser");
        assert(created.isPresent());
    }

    // ---------- UPDATE EMPLOYEE ----------

    @Test
    void updateEmployeeUpdatesName() throws Exception {
        String json = """
        {
          "name": "Updated Name"
        }
        """;

        mvc.perform(patch("/api/employees/" + toomas.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNoContent());

        Employee updated = employeeRepository.findById(toomas.getId()).orElseThrow();
        assert(updated.getName().equals("Updated Name"));
    }

    // ---------- UPDATE ORGANIZATION ----------

    @Test
    void updateEmployeeOrganizationIdUpdatesOrganization() throws Exception {
        String json = """
        {
          "organizationId": 2
        }
        """;

        mvc.perform(patch("/api/employees/" + toomas.getId() + "/organization-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNoContent());

        Employee updated = employeeRepository.findById(toomas.getId()).orElseThrow();
        assert(updated.getOrganizationId().equals(2));
    }

    // ---------- DELETE EMPLOYEE ----------

    @Test
    void deleteEmployeeRemovesEmployee() throws Exception {
        Employee employee = employeeRepository.findById(100)
                .orElseThrow();

        TestSecurityUtils.mockEmployeeAuth(employee.getId(), employee.getUsername());

        mvc.perform(delete("/api/employees/" + employee.getId()))
                .andExpect(status().isNoContent());

        assertTrue(employeeRepository.findById(employee.getId()).isEmpty());
    }
}
