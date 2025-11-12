package ee.taltech.iti0302.controller.schedule;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import ee.taltech.iti0302.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/schedules")
@Slf4j
@RequiredArgsConstructor
public class ScheduleController {
    private final ScheduleService scheduleService;

    @GetMapping("/{id}")
    public List<ScheduleResponseDto> getSchedulesFromOrganization(@PathVariable("id") Integer organizationId) {
        return scheduleService.getSchedulesFromOrganization(organizationId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postSchedule(@RequestBody ScheduleResponseDto request) {
        log.info("ID: " + request.getId() + "\n" +
        " Start time: " + request.getStartTime() + "\n" +
        " End time: " + request.getEndTime() + "\n" +
        " OrganizationID: " + request.getOrganizationId() + "\n");

        return scheduleService.postSchedule(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(@PathVariable("id") Integer id) {
        scheduleService.deleteSchedule(id);
    }
    
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSchedule(@PathVariable("id") Integer id, @RequestBody ScheduleResponseDto schedule) {
        scheduleService.updateSchedule(id, schedule);
    }
}
