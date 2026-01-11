package ee.taltech.iti0302.repository.shift;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Integer>, JpaSpecificationExecutor<Shift> {
    List<Shift> findByEmployeeId(Integer employeeId);
    List<Shift> findByScheduleId(Integer scheduleId);
    Optional<Shift> findById(Integer shiftId);

    @Modifying
    @Transactional
    void deleteByScheduleId(Integer scheduleId);
}
