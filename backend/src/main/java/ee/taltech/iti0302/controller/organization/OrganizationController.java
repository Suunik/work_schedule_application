package ee.taltech.iti0302.controller.organization;

import java.util.List;

import ee.taltech.iti0302.config.LoginResponse;
import ee.taltech.iti0302.config.SecurityUtils;
import ee.taltech.iti0302.controller.schedule.ScheduleResponseDto;
import jakarta.validation.Valid;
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

import ee.taltech.iti0302.service.OrganizationService;
import ee.taltech.iti0302.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/organizations")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization management APIs")
public class OrganizationController {

    private final OrganizationService organizationService;
    private final ScheduleService scheduleService;

    @Operation(
    summary = "Get an organization with the ID from the system.",
    description = "Returns the organization with the given ID if it exists."
    )
    @GetMapping("/{id}")
    public OrganizationResponseDto getOrganization(@PathVariable("id") Integer id) {
        return organizationService.getOrganization(id);
    }

    @Operation(
    summary = "Get a list of organizations from the system.",
    description = "Returns every organization that exist in the system."
    )
    @GetMapping
    public List<OrganizationResponseDto> getOrganizations() {
        return organizationService.getOrganizations();
    }

    @Operation(
    summary = "Get a list of schedule with the organization ID from the system.",
    description = "Returns a list of schedules with the given organization ID if any exist."
    )
    @GetMapping("/{id}/schedules")
    public List<ScheduleResponseDto> getSchedulesFromOrganization(@PathVariable("id") Integer organizationId) {
        return scheduleService.getSchedulesFromOrganization(organizationId);
    }

    @Operation(
    summary = "Register a organization into the system.",
    description = "Organization is registered into the system and is able to log in."
    )
    @ApiResponse(responseCode = "201", description = "Organization created successfully")
    @PostMapping("/public")
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postOrganization(@Valid @RequestBody CreateOrganizationRequest request) {
        return organizationService.createOrganization(request);
    }

    @Operation(
    summary = "Delete organization from the system.",
    description = "Organization is deleted from the system and is no longer able to log in."
    )
    @ApiResponse(responseCode = "204", description = "Organization deleted successfully")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrganization(@PathVariable("id") Integer id) {
        organizationService.deleteOrganization(id);
    }

    @Operation(
    summary = "Update organization data in the system.",
    description = "Organization data is update in the system."
    )
    @ApiResponse(responseCode = "204", description = "Organization updated successfully")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateOrganization(@PathVariable("id") Integer id, @Valid @RequestBody OrganizationUpdateDto organization) {
        organizationService.updateOrganization(id, organization);
    }

    @Operation(
    summary = "Log in the organization.",
    description = "Log in the organization and return the JWT."
    )
    @PostMapping("/public/login")
    public LoginResponse login(@RequestBody OrganizationLoginRequest request) {
        return organizationService.login(request);
    }

    @Operation(
    summary = "Get logged in organizations data.",
    description = "Return the logged in organization data."
    )
    @GetMapping("/me")
    public OrganizationResponseDto getCurrentOrganization() {
        Integer id = SecurityUtils.getOrganizationId();
        return organizationService.getOrganization(id);
    }
}
