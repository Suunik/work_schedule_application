package ee.taltech.iti0302.controller.shift;

import ee.taltech.iti0302.service.ShiftService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts")
@Slf4j
@RequiredArgsConstructor
public class ShiftController {
    private final ShiftService shiftService;

    @GetMapping("/schedules/{id}")
    public List<ShiftResponseDto> getShiftsBySchedule(@PathVariable("id") Integer scheduleId) {
        return shiftService.getShiftsByScheduleId(scheduleId);
    }

    @GetMapping("/employees/{id}")
    public List<ShiftResponseDto> getShiftsByEmployee(@PathVariable("id") Integer employeeId) {
        return shiftService.getShiftsByEmployeeId(employeeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postShift(@RequestBody ShiftResponseDto request) {
        log.info("ID: " + request.getId() + "\n" +
                " Employee ID: " + request.getEmployeeId() + "\n" +
                " Schedule ID: " + request.getScheduleId() + "\n" +
                " Start time: " + request.getStartTime() + "\n" +
                " End time: " + request.getEndTime() + "\n");

        return shiftService.postShift(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteShift(@PathVariable("id") Integer id) {
        shiftService.deleteShift(id);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateShift(@PathVariable("id") Integer id, @RequestBody ShiftResponseDto shift) {
        shiftService.updateShift(id, shift);
    }
}
