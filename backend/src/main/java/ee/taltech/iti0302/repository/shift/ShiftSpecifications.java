package ee.taltech.iti0302.repository.shift;

import java.time.LocalDateTime;

import lombok.experimental.UtilityClass;

import org.springframework.data.jpa.domain.Specification;

@UtilityClass
public class ShiftSpecifications {

    public static Specification<Shift> hasEmployeeId(Integer employeeId) {
        return (root, query, cb) ->
                cb.equal(root.get("employeeId"), employeeId);
    }

    public static Specification<Shift> hasFutureDate() {
        return (root, query, cb) ->
            cb.greaterThan(root.get("startTime"), LocalDateTime.now());
    }

    public static Specification<Shift> overlaps(LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) ->
                cb.and(
                    cb.lessThan(root.get("startTime"), end),
                    cb.greaterThan(root.get("endTime"), start)
                );
    }
}
