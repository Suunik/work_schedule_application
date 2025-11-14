package ee.taltech.iti0302.controller.organization;

import java.util.List;

import ee.taltech.iti0302.config.LoginResponse;
import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    @GetMapping("/organizations/{id}")
    public OrganizationResponseDto getOrganization(@PathVariable("id") Integer id) {
        return organizationService.getOrganization(id);
    }

    @GetMapping("/organizations")
    public List<OrganizationResponseDto> getOrganizations() {
        return organizationService.getOrganizations();
    }

    @PostMapping("/public/organizations")
    @ResponseStatus(HttpStatus.CREATED)
    public boolean postOrganization(@RequestBody CreateOrganizationRequest request) {
        log.info(" Name: " + request.getName() + "\n" +
        " Address: " + request.getAddress() + "\n");

        return organizationService.createOrganization(request);
    }

    @DeleteMapping("/organizations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrganization(@PathVariable("id") Integer id) {
        organizationService.deleteOrganization(id);
    }

    @PatchMapping("/organizations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateOrganization(@PathVariable("id") Integer id,
                                                              @RequestBody OrganizationResponseDto organization) {
        organizationService.updateOrganization(id, organization);
    }

    @PostMapping("/public/organizations/login")
    public LoginResponse login(@RequestBody OrganizationLoginRequest request) {
        return organizationService.login(request);
    }

    @GetMapping("/organizations/me")
    public OrganizationResponseDto getCurrentOrganization(Authentication authentication) {
        String name = authentication.getName();
        return organizationService.getOrganizationByName(name);
    }
}
