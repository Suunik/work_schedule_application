package ee.taltech.iti0302.repository.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer>, JpaSpecificationExecutor<Employee> {
    Optional<Employee> findByUsername(String username);
    Optional<Employee> findById(Integer id);
    boolean existsByIdAndOrganizationId(Integer id, Integer organizationId);

}
