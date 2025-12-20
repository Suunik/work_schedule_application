package ee.taltech.iti0302.repository.employee;

import org.springframework.data.jpa.domain.Specification;

import lombok.experimental.UtilityClass;

@UtilityClass
public class EmployeeSpecifications {
    public static Specification<Employee> hasOrganizationId(Integer organizationId) {
        return (root, query, cb) ->
                cb.equal(root.get("organizationId"), organizationId);
    }
}
