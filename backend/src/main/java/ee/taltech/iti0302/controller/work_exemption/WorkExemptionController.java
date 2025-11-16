package ee.taltech.iti0302.controller.work_exemption;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ee.taltech.iti0302.service.WorkExemptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/work-exemptions")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Work exemptions", description = "Work exemptions management APIs")
public class WorkExemptionController {
    private final WorkExemptionService workExemptionService;

    @Operation(
    summary = "Get a list of work exemptions with the employees ID.",
    description = "Returns the every work exemption that is connected to the employees id."
    )
    @GetMapping("/{id}")
    public List<WorkExemptionResponseDto> getEmployeeWorkExemptions(@PathVariable("id") Integer id) {
        return workExemptionService.getEmployeeWorkExemptions(id);
    }

    @Operation(
    summary = "Register a work exemption into the system.",
    description = "Work exemption is registered into the system."
    )
    @ApiResponse(responseCode = "201", description = "Work exemption created successfully")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postWorkExemption(@RequestBody WorkExemptionResponseDto request) {
        log.info("ID: " + request.getId() + "\n" +
        " Employee id: " + request.getEmployeeId() + "\n" +
        " Start time: " + request.getStartTime() + "\n" +
        " End time: " + request.getEndTime() + "\n");

        return workExemptionService.postWorkExemption(request);
    }

    @Operation(
    summary = "Delete work exemption from the system.",
    description = "Work exemption is deleted from the system."
    )
    @ApiResponse(responseCode = "204", description = "Work exemption deleted successfully")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorkExemption(@PathVariable("id") Integer id) {
        workExemptionService.deleteWorkExemption(id);
    }

    @Operation(
    summary = "Update work exemption data in the system.",
    description = "Work exemption data is updated in the system."
    )
    @ApiResponse(responseCode = "204", description = "Work exemption updated successfully")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateWorkExemption(@PathVariable("id") Integer id,
                                                              @RequestBody WorkExemptionResponseDto exemption) {
        workExemptionService.updateWorkExemption(id, exemption);
    }
}
