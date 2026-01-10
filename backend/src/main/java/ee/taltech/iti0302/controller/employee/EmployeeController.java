package ee.taltech.iti0302.controller.employee;

import ee.taltech.iti0302.config.LoginResponse;
import ee.taltech.iti0302.config.SecurityUtils;
import ee.taltech.iti0302.controller.work_exemption.WorkExemptionResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ee.taltech.iti0302.service.EmployeeService;
import ee.taltech.iti0302.service.WorkExemptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management APIs")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final WorkExemptionService workExemptionService;

    @Operation(
        summary = "Get an employee with the ID from the system.",
        description = "Returns the employee with the given ID if it exists."
    )
    @GetMapping("/{id}")
    public EmployeeResponseDto getEmployee(@PathVariable("id") Integer id) {
        return employeeService.getEmployee(id);
    }

    @Operation(
        summary = "Get a list of employees",
        description = "Returns all employees, optionally filtered by organizationId"
    )
    @GetMapping
    public List<EmployeeResponseDto> getEmployees(@RequestParam(required = false) Integer organizationId) {
        return employeeService.getEmployees(organizationId);
    }

    @Operation(
    summary = "Register a user into the system.",
    description = "User is registered into the system and is able to log in."
    )
    @ApiResponse(responseCode = "201", description = "Employee created successfully")
    @PostMapping("/public")
    @ResponseStatus(HttpStatus.CREATED)
    public void createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        employeeService.createEmployee(request);
    }

    @Operation(
    summary = "Delete employee from the system.",
    description = "Employee is deleted from the system and is no longer able to log in."
    )
    @ApiResponse(responseCode = "204", description = "Employee deleted successfully")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable("id") Integer id) {
        employeeService.deleteEmployee(id);
    }

    @Operation(
    summary = "Update employee data in the system.",
    description = "Employees data is updated in the system."
    )
    @ApiResponse(responseCode = "204", description = "Employee updated successfully")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateEmployee(@PathVariable("id") Integer id, @Valid @RequestBody EmployeeUpdateDto employee) {
        employeeService.updateEmployee(id, employee);
    }

    @ApiResponse(responseCode = "204", description = "Organization ID updated successfully")
    @PatchMapping("/{id}/organization-id")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateEmployeeOrganizationId(@PathVariable("id") Integer id,
                                             @RequestBody EmployeeOrganizationIdUpdateDto employee) {
        employeeService.updateEmployeeOrganizationId(id, employee);
    }

    @Operation(
    summary = "Get logged in employees data.",
    description = "Return the logged in employees data."
    )
    @GetMapping("/me")
    public EmployeeResponseDto getCurrentEmployee() {
        Integer id = SecurityUtils.getUserId();
        return employeeService.getEmployee(id);
    }

    @Operation(
    summary = "Log in the employee.",
    description = "Log in the employee and return the JWT."
    )
    @PostMapping("/public/login")
    public LoginResponse login(@RequestBody EmployeeLoginRequest request) {
        return employeeService.login(request);
    }

    @Operation(
    summary = "Get a list of work exemptions with the employees ID.",
    description = "Returns the every work exemption that is connected to the employees id."
    )
    @GetMapping("/{id}/work-exemptions")
    public List<WorkExemptionResponseDto> getEmployeeWorkExemptions(@PathVariable("id") Integer id) {
        return workExemptionService.getEmployeeWorkExemptions(id);
    }

}
