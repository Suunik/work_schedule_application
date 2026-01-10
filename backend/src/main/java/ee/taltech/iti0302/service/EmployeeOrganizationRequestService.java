package ee.taltech.iti0302.service;

import java.util.List;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.exception.EmployeeAlreadyHasRequest;
import ee.taltech.iti0302.exception.EmployeeAlreadyInThisOrganization;
import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.employee_organization_request.CreateEmployeeOrganizationRequestResponseDto;
import ee.taltech.iti0302.controller.employee_organization_request.EmployeeOrganizationRequestResponseDto;
import ee.taltech.iti0302.controller.employee_organization_request.UpdateEmployeeOrganizationRequestResponseDto;
import ee.taltech.iti0302.mapper.EmployeeOrganizationRequestMapper;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequest;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequestRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmployeeOrganizationRequestService {
    private final EmployeeOrganizationRequestRepository employeeOrganizationRequestRepository;
    private final EmployeeOrganizationRequestMapper employeeOrganizationRequestMapper;
    private final EmployeeService employeeService;
    private final AuthenticationCheck authenticationCheck;

    public List<EmployeeOrganizationRequestResponseDto> getRequestsByEmployeeId(Integer id) {
        authenticationCheck.checkAuthenticationForEmployeeAndOrganizationEndpoints(id);
        List<EmployeeOrganizationRequest> requests = employeeOrganizationRequestRepository.findByEmployeeId(id);

        return employeeOrganizationRequestMapper.mapToDto(requests);
    }

    public void createRequest(CreateEmployeeOrganizationRequestResponseDto request) {
        String employeeUsername = request.getEmployeeUsername();
        EmployeeResponseDto employee = employeeService.getEmployeeByUsername(employeeUsername);

        Integer employeeId = employee.getId();
        Integer organizationId = request.getOrganizationId();
        authenticationCheck.checkAuthenticationForOrganizationEndpoints(organizationId);

        EmployeeOrganizationRequest foundRequest = employeeOrganizationRequestRepository
                .findByEmployeeIdAndOrganizationId(employeeId, organizationId);

        if (foundRequest != null && "pending".equals(foundRequest.getStatus())) {
            throw new EmployeeAlreadyHasRequest(employeeUsername + " has already received a request.");
        }

        if (employee.getOrganizationId() != null &&
                employee.getOrganizationId().equals(organizationId)) {
            throw new EmployeeAlreadyInThisOrganization(employeeUsername + " is already in this organization.");
        }

        employeeOrganizationRequestRepository.save(employeeOrganizationRequestMapper.toEntity(request));
    }

    public void updateStatus(UpdateEmployeeOrganizationRequestResponseDto request) {
        EmployeeOrganizationRequest entity = employeeOrganizationRequestRepository.findById(request.getId())
                .orElseThrow(() -> new EntityNotFoundException("Request not found with id: " + request.getId()));

        entity.setStatus(request.getNewStatus());

        employeeOrganizationRequestRepository.save(entity);
    }
}
