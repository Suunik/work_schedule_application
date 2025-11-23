package ee.taltech.iti0302.repository.shift;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Integer> {
    List<Shift> findByEmployeeId(Integer employeeId);
    List<Shift> findByScheduleId(Integer scheduleId);
    Optional<Shift> findById(Integer shiftId);

}
