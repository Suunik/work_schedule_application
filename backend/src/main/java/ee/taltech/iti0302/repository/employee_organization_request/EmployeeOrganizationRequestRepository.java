package ee.taltech.iti0302.repository.employee_organization_request;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeOrganizationRequestRepository extends JpaRepository<EmployeeOrganizationRequest, Integer> {
    List<EmployeeOrganizationRequest> findByEmployeeId(Integer employeeId);
    EmployeeOrganizationRequest findByEmployeeIdAndOrganizationId(Integer employeeId, Integer organizationId);
}