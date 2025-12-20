package ee.taltech.iti0302.controller.employee_organization_request;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ee.taltech.iti0302.service.EmployeeOrganizationRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employee-organization-request")
@RequiredArgsConstructor
@Tag(
    name = "EmployeesOrganizationRequest",
    description = "Organization request for employee to join the organizationmanagement APIs")
public class EmployeeOrganizationRequestController {

    private final EmployeeOrganizationRequestService employeeOrganizationRequestService;

    @Operation(
        summary = "Get all requests with the given employee id.",
        description = "Returns every the request with the given employees ID if any exists."
    )
    @GetMapping("/employees/{id}")
    public List<EmployeeOrganizationRequestResponseDto> getRequestsByEmployeeId(@PathVariable("id") Integer id,
                                                                                Authentication authentication) {
        return employeeOrganizationRequestService.getRequestsByEmployeeId(id, authentication);
    }

    @Operation(
    summary = "Add a request entry into the system.",
    description = "Organizations request is added to the system and is available for receiving."
    )
    @ApiResponse(responseCode = "201", description = "Request created successfully")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createRequest(@RequestBody CreateEmployeeOrganizationRequestResponseDto request) {
        employeeOrganizationRequestService.createRequest(request);
    }

    @Operation(
    summary = "Update the status of the request.",
    description = "Status of the request is updated and saved into the system."
    )
    @PatchMapping("/status")
    public void updateStatus(@RequestBody UpdateEmployeeOrganizationRequestResponseDto request) {
        employeeOrganizationRequestService.updateStatus(request);
    }
}
