package ee.taltech.iti0302.repository.shift;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Integer>, JpaSpecificationExecutor<Shift> {
    List<Shift> findByEmployeeId(Integer employeeId);
    List<Shift> findByScheduleId(Integer scheduleId);

}
