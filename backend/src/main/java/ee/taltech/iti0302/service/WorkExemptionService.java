package ee.taltech.iti0302.service;

import java.util.List;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.work_exemption.WorkExemptionResponseDto;
import ee.taltech.iti0302.mapper.WorkExemptionMapper;
import ee.taltech.iti0302.repository.work_exemption.WorkExemption;
import ee.taltech.iti0302.repository.work_exemption.WorkExemptionRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WorkExemptionService {

    private final WorkExemptionRepository workExemptionRepository;
    private final WorkExemptionMapper workExemptionMapper;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Work exemption not found";

    public List<WorkExemptionResponseDto> getEmployeeWorkExemptions(Integer id) {
        List<WorkExemption> workExemptions = workExemptionRepository.findByEmployeeId(id);

        return workExemptionMapper.mapToDto(workExemptions);
    }

    public boolean postWorkExemption(WorkExemptionResponseDto request) {
        WorkExemption workExemption = workExemptionMapper.toEntity(request);
        workExemptionRepository.save(workExemption);

        return true;
    }

    public void deleteWorkExemption(Integer id) {
        WorkExemption workExemption = workExemptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        workExemptionRepository.delete(workExemption);
    }

    public void updateWorkExemption(Integer id, WorkExemptionResponseDto updates) {
        WorkExemption workExemption = workExemptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        workExemptionMapper.updateEntityFromDto(updates, workExemption);
        workExemptionRepository.save(workExemption);
    }
    
}
