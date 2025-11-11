package ee.taltech.iti0302.repository.schedule;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {

     List<Schedule> findByOrganizationId(Integer organizationId);

}