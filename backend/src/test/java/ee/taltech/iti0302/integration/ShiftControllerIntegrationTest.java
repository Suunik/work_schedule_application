package ee.taltech.iti0302.integration;

import ee.taltech.iti0302.repository.employee.Employee;
import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import ee.taltech.iti0302.repository.schedule.Schedule;
import ee.taltech.iti0302.repository.schedule.ScheduleRepository;
import ee.taltech.iti0302.repository.shift.Shift;
import ee.taltech.iti0302.repository.shift.ShiftRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.liquibase.change-log=classpath:/db/changelog/changelog-master-test.xml"
})
@AutoConfigureMockMvc
@Transactional
class ShiftControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private ShiftRepository shiftRepository;

    private Employee toomas;
    private Schedule schedule;
    private Shift shift;

    @BeforeEach
    void setup() {
        // Load employee from test data (id=100)
        toomas = employeeRepository.findById(100).orElseThrow();
        TestSecurityUtils.mockEmployeeAuth(toomas.getId(), toomas.getUsername());

        // Load schedule from test data (id=201)
        schedule = scheduleRepository.findById(201).orElseThrow();

        // Load shift from test data (id=100)
        shift = shiftRepository.findById(100).orElseThrow();
    }

    @Test
    void getShiftsByEmployee() throws Exception {
        mvc.perform(get("/api/shifts/employees/" + toomas.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeId", is(toomas.getId())))
                .andExpect(jsonPath("$[0].scheduleId", is(schedule.getId())));
    }

    @Test
    void getFutureShiftsByEmployee() throws Exception {
        // Update shift to be in the future
        shift.setStartTime(LocalDateTime.now().plusHours(1));
        shift.setEndTime(LocalDateTime.now().plusHours(3));
        shiftRepository.save(shift);

        mvc.perform(get("/api/shifts/employees/" + toomas.getId() + "/future"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeId", is(toomas.getId())));
    }

    @Test
    void getShiftsBySchedule() throws Exception {
        mvc.perform(get("/api/shifts/schedules/" + schedule.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].scheduleId", is(schedule.getId())))
                .andExpect(jsonPath("$[0].employeeId", is(toomas.getId())));
    }

    @Test
    void postShift() throws Exception {
        String json = """
            {
              "employeeId": %d,
              "scheduleId": %d,
              "startTime": "%s",
              "endTime": "%s"
            }
            """.formatted(
                toomas.getId(),
                schedule.getId(),
                LocalDateTime.now().plusHours(4),
                LocalDateTime.now().plusHours(6)
        );

        mvc.perform(post("/api/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void updateShift() throws Exception {
        String json = """
            {
              "employeeId": %d,
              "scheduleId": %d,
              "startTime": "%s",
              "endTime": "%s"
            }
            """.formatted(
                toomas.getId(),
                schedule.getId(),
                LocalDateTime.now().plusHours(2),
                LocalDateTime.now().plusHours(4)
        );

        mvc.perform(patch("/api/shifts/" + shift.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteShift() throws Exception {
        mvc.perform(delete("/api/shifts/" + shift.getId()))
                .andExpect(status().isNoContent());
    }
}
