package ee.taltech.iti0302.controller.shift;

import ee.taltech.iti0302.service.ShiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Shifts", description = "Shitfs management APIs")
public class ShiftController {
    private final ShiftService shiftService;

    @Operation(
    summary = "Get a shift with the ID from the system.",
    description = "Returns the shift with the given ID if it exists."
    )
    @GetMapping("/schedules/{id}")
    public List<ShiftResponseDto> getShiftsBySchedule(@PathVariable("id") Integer scheduleId) {
        return shiftService.getShiftsByScheduleId(scheduleId);
    }

    @Operation(
    summary = "Get a future shifts with the employeeID from the system.",
    description = "Returns the future shifts with the given employee ID if it exists."
    )
    @GetMapping("/employees/{id}/future")
    public List<ShiftResponseDto> getFutureShiftsByEmployee(@PathVariable("id") Integer employeeId) {
        return shiftService.getFutureShiftsByEmployeeId(employeeId);
    }

    @Operation(
    summary = "Get all the shifts with the employeeId from the system.",
    description = "Returns every shift that a given employee has."
    )
    @GetMapping("/employees/{id}")
    public List<ShiftResponseDto> getShiftsByEmployee(@PathVariable("id") Integer employeeId) {
        return shiftService.getShiftsByEmployeeId(employeeId);
    }

    @Operation(
    summary = "Register a shift into the system.",
    description = "Shift is registered into the system."
    )
    @ApiResponse(responseCode = "201", description = "Shift created successfully")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postShift(@RequestBody ShiftResponseDto request) {
        return shiftService.postShift(request);
    }
    
    @Operation(
    summary = "Delete shift from the system.",
    description = "Shift is deleted from the system."
    )
    @ApiResponse(responseCode = "204", description = "Shift deleted successfully")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteShift(@PathVariable("id") Integer id) {
        shiftService.deleteShift(id);
    }

    @Operation(
    summary = "Update shift data in the system.",
    description = "Shifts data is updated in the system."
    )
    @ApiResponse(responseCode = "204", description = "Shift updated successfully")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateShift(@PathVariable("id") Integer id, @RequestBody ShiftResponseDto shift) {
        shiftService.updateShift(id, shift);
    }


}
