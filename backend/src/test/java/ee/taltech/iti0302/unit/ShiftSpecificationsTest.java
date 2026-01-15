package ee.taltech.iti0302.unit;
import ee.taltech.iti0302.repository.shift.Shift;
import ee.taltech.iti0302.repository.shift.ShiftSpecifications;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShiftSpecificationsTest {

    @Mock
    private Root<Shift> root;

    @Mock
    private CriteriaQuery<?> query;

    @Mock
    private CriteriaBuilder cb;

    @Mock
    private Predicate predicate;

    @Mock
    private Path<Integer> employeeIdPath;

    @Mock
    private Path<LocalDateTime> startTimePath;

    @Mock
    private Path<LocalDateTime> endTimePath;

    /* -------------------- hasEmployeeId -------------------- */

    @Test
    void hasEmployeeIdCreatesPredicate() {
        doReturn(employeeIdPath).when(root).get("employeeId");
        when(cb.equal(employeeIdPath, 5)).thenReturn(predicate);

        Specification<Shift> spec = ShiftSpecifications.hasEmployeeId(5);
        Predicate result = spec.toPredicate(root, query, cb);

        assertNotNull(result);
    }

    /* -------------------- hasFutureDate -------------------- */

    @Test
    void hasFutureDateCreatesPredicate() {
        doReturn(startTimePath).when(root).get("startTime");
        when(cb.greaterThan(eq(startTimePath), any(LocalDateTime.class))).thenReturn(predicate);

        Specification<Shift> spec = ShiftSpecifications.hasFutureDate();
        Predicate result = spec.toPredicate(root, query, cb);

        assertNotNull(result);
    }

    @Test
    void overlapsCreatesPredicate() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusHours(2);

        doReturn(startTimePath).when(root).get("startTime");
        doReturn(endTimePath).when(root).get("endTime");

        Predicate p1 = mock(Predicate.class);
        Predicate p2 = mock(Predicate.class);

        when(cb.lessThan(startTimePath, end)).thenReturn(p1);
        when(cb.greaterThan(endTimePath, start)).thenReturn(p2);
        when(cb.and(p1, p2)).thenReturn(predicate);

        Specification<Shift> spec = ShiftSpecifications.overlaps(start, end);
        Predicate result = spec.toPredicate(root, query, cb);

        assertNotNull(result);
    }
}
