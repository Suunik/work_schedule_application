package ee.taltech.iti0302.config;

import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticationCheck {
    private final EmployeeRepository employeeRepository;
    private static final String EMPLOYEE = "employee";
    private static final String ORGANIZATION = "organization";

    public void checkAuthenticationForEmployeeAndOrganizationEndpoints(Integer id) {
        String role = SecurityUtils.getRole();

        if (EMPLOYEE.equals(role)) {
            Integer tokenId = SecurityUtils.getUserId();
            if (!id.equals(tokenId)) {
                throw new AccessDeniedException("Access denied!");
            }
        } else if (ORGANIZATION.equals(role)) {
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

        if (EMPLOYEE.equals(role)) {
            throw new AccessDeniedException("Access denied!");
        } else if (ORGANIZATION.equals(role)) {
            Integer loggedInOrganizationId = SecurityUtils.getOrganizationId();
            if (!id.equals(loggedInOrganizationId)) {
                throw new AccessDeniedException("Access denied!");
            }
        }
    }

    public void checkAuthenticationForEmployeeEndpoints(Integer id) {
        String role = SecurityUtils.getRole();

        if (ORGANIZATION.equals(role)) {
            throw new AccessDeniedException("Access denied!");
        } else if (EMPLOYEE.equals(role)) {
            Integer loggedInEmployeeId = SecurityUtils.getUserId();
            if (!id.equals(loggedInEmployeeId)) {
                throw new AccessDeniedException("Access denied!");
            }
        }
    }
}
