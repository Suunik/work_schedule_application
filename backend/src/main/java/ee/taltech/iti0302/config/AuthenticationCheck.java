package ee.taltech.iti0302.config;

import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticationCheck {
    private final EmployeeRepository employeeRepository;

    public void checkAuthenticationForEmployeeEndpoints(Integer id) {
        String role = SecurityUtils.getRole();

        if ("employee".equals(role)) {
            Integer tokenId = SecurityUtils.getUserId();
            if (!id.equals(tokenId)) {
                throw new AccessDeniedException("Access denied!");
            }
        } else if ("organization".equals(role)) {
            Integer organizationId = SecurityUtils.getOrganizationId();
            boolean belongsToOrganization = employeeRepository.existsByIdAndOrganizationId(id, organizationId);
            if (!belongsToOrganization) {
                throw new AccessDeniedException("Access denied!");
            }
        } else {
            throw new AccessDeniedException("Access denied!");
        }
    }

    public void checkAuthenticationForOrganizationEndpoints(Integer id) {
        String role = SecurityUtils.getRole();

        if ("employee".equals(role)) {
            throw new AccessDeniedException("Access denied!");
        } else if ("organization".equals(role)) {
            Integer loggedInOrganizationId = SecurityUtils.getOrganizationId();
            if (!id.equals(loggedInOrganizationId)) {
                throw new AccessDeniedException("Access denied!");
            }
        }
    }
}
