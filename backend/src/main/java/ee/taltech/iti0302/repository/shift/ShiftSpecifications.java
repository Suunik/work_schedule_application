package ee.taltech.iti0302.repository.shift;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

public class ShiftSpecifications {

    private ShiftSpecifications(){}

    public static Specification<Shift> hasEmployeeId(Integer employeeId) {
        return (root, query, cb) ->
                cb.equal(root.get("employeeId"), employeeId);
    }

    public static Specification<Shift> hasFutureDate() {
        return (root, query, cb) ->
            cb.greaterThan(root.get("startTime"), LocalDateTime.now());
    }
}

