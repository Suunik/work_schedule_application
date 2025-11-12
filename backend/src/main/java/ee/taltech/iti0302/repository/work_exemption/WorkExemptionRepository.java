package ee.taltech.iti0302.repository.work_exemption;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkExemptionRepository extends JpaRepository<WorkExemption, Integer> {
    List<WorkExemption> findByEmployeeId(Integer employeeId);
    
}
