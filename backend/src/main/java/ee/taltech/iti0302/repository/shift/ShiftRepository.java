package ee.taltech.iti0302.repository.shift;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Integer> {
    List<Shift> findByEmployeeId(Integer employeeId);
    List<Shift> findByScheduleId(Integer scheduleId);

}
