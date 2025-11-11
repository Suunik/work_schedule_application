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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/work-exemptions")
@Slf4j
@RequiredArgsConstructor
public class WorkExemptionController {
    private final WorkExemptionService workExemptionService;

    @GetMapping("/{id}")
    public List<WorkExemptionResponseDto> getEmployeeWorkExemptions(@PathVariable("id") Integer id) {
        return workExemptionService.getEmployeeWorkExemptions(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postWorkExemption(@RequestBody WorkExemptionResponseDto request) {
        log.info("ID: " + request.getId() + "\n" +
        " Employee id: " + request.getEmployeeId() + "\n" +
        " Start time: " + request.getStartTime() + "\n" +
        " End time: " + request.getEndTime() + "\n");

        return workExemptionService.postWorkExemption(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorkExemption(@PathVariable("id") Integer id) {
        workExemptionService.deleteWorkExemption(id);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateWorkExemption(@PathVariable("id") Integer id,
                                                              @RequestBody WorkExemptionResponseDto exemption) {
        workExemptionService.updateWorkExemption(id, exemption);
    }
}
