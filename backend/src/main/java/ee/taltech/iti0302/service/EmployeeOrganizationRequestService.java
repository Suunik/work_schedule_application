package ee.taltech.iti0302.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.employee_organization_request.CreateEmployeeOrganizationRequestResponseDto;
import ee.taltech.iti0302.controller.employee_organization_request.EmployeeOrganizationRequestResponseDto;
import ee.taltech.iti0302.mapper.EmployeeOrganizationRequestMapper;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequest;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmployeeOrganizationRequestService {
    private final EmployeeOrganizationRequestRepository employeeOrganizationRequestRepository;
    private final EmployeeOrganizationRequestMapper employeeOrganizationRequestMapper;

    public List<EmployeeOrganizationRequestResponseDto> getRequestsByEmployeeId(Integer id) {
        List<EmployeeOrganizationRequest> requests = employeeOrganizationRequestRepository.findByEmployeeId(id);

        return employeeOrganizationRequestMapper.mapToDto(requests);
    }

    public boolean createRequest(CreateEmployeeOrganizationRequestResponseDto request) {
        employeeOrganizationRequestRepository.save(employeeOrganizationRequestMapper.toEntity(request));

        return true;
    }
    
}
