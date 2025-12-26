package ee.taltech.iti0302.service;

import java.util.List;

import ee.taltech.iti0302.config.AuthenticationCheck;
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
    private final AuthenticationCheck authenticationCheck;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Work exemption not found";

    public List<WorkExemptionResponseDto> getEmployeeWorkExemptions(Integer id) {
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(id);
        List<WorkExemption> workExemptions = workExemptionRepository.findByEmployeeId(id);

        return workExemptionMapper.mapToDto(workExemptions);
    }

    public boolean postWorkExemption(WorkExemptionResponseDto request) {
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(request.getEmployeeId());
        WorkExemption workExemption = workExemptionMapper.toEntity(request);
        workExemptionRepository.save(workExemption);

        return true;
    }

    public void deleteWorkExemption(Integer id) {
        WorkExemption workExemption = workExemptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(workExemption.getEmployeeId());
        workExemptionRepository.delete(workExemption);
    }

    public void updateWorkExemption(Integer id, WorkExemptionResponseDto updates) {
        WorkExemption workExemption = workExemptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(workExemption.getEmployeeId());
        workExemptionMapper.updateEntityFromDto(updates, workExemption);
        workExemptionRepository.save(workExemption);
    }
    
}
