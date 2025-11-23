package ee.taltech.iti0302.repository.schedule;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {
    List<Schedule> findByOrganizationId(Integer organizationId);
    Optional<Schedule> findById(Integer id);
}