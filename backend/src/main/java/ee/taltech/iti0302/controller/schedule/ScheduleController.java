package ee.taltech.iti0302.controller.schedule;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import ee.taltech.iti0302.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/schedules")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Schedules", description = "Schedules management APIs")
public class ScheduleController {
    private final ScheduleService scheduleService;

    @Operation(
    summary = "Get a schedule with the ID from the system.",
    description = "Returns the schedule with the given ID if it exists."
    )
    @GetMapping("/{id}")
    public List<ScheduleResponseDto> getSchedulesFromOrganization(@PathVariable("id") Integer organizationId) {
        return scheduleService.getSchedulesFromOrganization(organizationId);
    }

    
    @Operation(
    summary = "Add a new schedule into the system.",
    description = "Schedule is added into the system."
    )
    @ApiResponse(responseCode = "201", description = "Schedule created successfully")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postSchedule(@RequestBody ScheduleResponseDto request) {
        log.info("ID: " + request.getId() + "\n" +
        " Start time: " + request.getStartTime() + "\n" +
        " End time: " + request.getEndTime() + "\n" +
        " OrganizationID: " + request.getOrganizationId() + "\n");

        return scheduleService.postSchedule(request);
    }

    @Operation(
    summary = "Delete schedule from the system.",
    description = "Schedule is deleted from the system."
    )
    @ApiResponse(responseCode = "204", description = "Schedule deleted successfully")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(@PathVariable("id") Integer id) {
        scheduleService.deleteSchedule(id);
    }
    
    
    @Operation(
    summary = "Update schedules data in the system.",
    description = "Schedules data is updated in the system."
    )
    @ApiResponse(responseCode = "204", description = "Schedule updated successfully")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSchedule(@PathVariable("id") Integer id, @RequestBody ScheduleResponseDto schedule) {
        scheduleService.updateSchedule(id, schedule);
    }
}
