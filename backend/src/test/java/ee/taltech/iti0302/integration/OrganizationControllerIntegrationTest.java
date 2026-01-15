package ee.taltech.iti0302.integration;

import ee.taltech.iti0302.repository.organization.Organization;
import ee.taltech.iti0302.repository.organization.OrganizationRepository;
import org.junit.jupiter.api.AfterEach;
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
class OrganizationControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private OrganizationRepository organizationRepository;

    private Organization testOrg;

    @BeforeEach
    void setup() {
        testOrg = organizationRepository.findByName("Test Org").orElseThrow();
        TestSecurityUtils.mockOrganizationAuth(testOrg.getId(), testOrg.getName());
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
          "name": "Test Org",
          "password": "ToomasTeras1"
        }
        """;

        mvc.perform(post("/api/organizations/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    // ---------- POST ----------

    @Test
    void createOrganization() throws Exception {
        String json = """
        {
            "name": "Test OrgNew",
            "address": "Test Street 123",
            "password": "TestOrgPass1"
        }
        """;

        mvc.perform(post("/api/organizations/public")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        // Verify in database
        Organization org = organizationRepository.findByName("Test OrgNew")
                .orElseThrow(() -> new AssertionError("Organization not found in DB"));

        assert org.getName().equals("Test OrgNew");
        assert org.getAddress().equals("Test Street 123");
        assert org.getPassword() != null && !org.getPassword().isBlank();
    }

    // ---------- GET ----------

    @Test
    void getOrganizationReturnsOrganization() throws Exception {
        mvc.perform(get("/api/organizations/" + testOrg.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Test Org")))
                .andExpect(jsonPath("$.address", is("Tallinn")));
    }

    @Test
    void getOrganizationsReturnsList() throws Exception {
        mvc.perform(get("/api/organizations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    void getCurrentOrganizationReturnsLoggedInOrganization() throws Exception {
        mvc.perform(get("/api/organizations/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(testOrg.getId())))
                .andExpect(jsonPath("$.name", is("Test Org")));
    }

    @Test
    void getEmployeesWhenOrganizationLoggedInReturnsOnlyOrgEmployees() throws Exception {
        mvc.perform(get("/api/employees")
                        .param("organizationId", testOrg.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].organizationId").value(100));
    }

    // ---------- UPDATE ----------

    @Test
    void updateOrganizationUpdatesData() throws Exception {
        String json = """
        {
          "address": "New Address"
        }
        """;

        mvc.perform(patch("/api/organizations/" + testOrg.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNoContent());

        Organization updated =
                organizationRepository.findById(testOrg.getId()).orElseThrow();

        assert(updated.getAddress().equals("New Address"));
    }

    // ---------- DELETE ----------

    @Test
    void deleteOrganizationRemovesOrganization() throws Exception {
        mvc.perform(delete("/api/organizations/" + testOrg.getId()))
                .andExpect(status().isNoContent());

        assert(organizationRepository.findById(testOrg.getId()).isEmpty());
    }
}
