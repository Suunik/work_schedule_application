package ee.taltech.iti0302.unit;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.controller.employee_organization_request.*;
import ee.taltech.iti0302.exception.EmployeeAlreadyHasRequest;
import ee.taltech.iti0302.exception.EmployeeAlreadyInThisOrganization;
import ee.taltech.iti0302.mapper.EmployeeOrganizationRequestMapper;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequest;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequestRepository;
import ee.taltech.iti0302.service.EmployeeOrganizationRequestService;
import ee.taltech.iti0302.service.EmployeeService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class EmployeeOrganizationRequestServiceTest {

    @Mock
    private EmployeeOrganizationRequestRepository employeeOrganizationRequestRepository;

    @Mock
    private EmployeeOrganizationRequestMapper employeeOrganizationRequestMapper;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private AuthenticationCheck authenticationCheck;

    @InjectMocks
    private EmployeeOrganizationRequestService requestService;

    /* -----------------------------------------
       getRequestsByEmployeeId
     ----------------------------------------- */

    @Test
    void getRequestsByEmployeeIdSuccess() {
        // given
        Integer employeeId = 1;
        EmployeeOrganizationRequest request = EmployeeOrganizationRequest.builder().id(1).build();
        EmployeeOrganizationRequestResponseDto dto = EmployeeOrganizationRequestResponseDto.builder().id(1).build();

        given(employeeOrganizationRequestRepository.findByEmployeeId(employeeId))
                .willReturn(List.of(request));
        given(employeeOrganizationRequestMapper.mapToDto(List.of(request)))
                .willReturn(List.of(dto));

        // when
        List<EmployeeOrganizationRequestResponseDto> result =
                requestService.getRequestsByEmployeeId(employeeId);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(employeeId);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    /* -----------------------------------------
       createRequest
     ----------------------------------------- */

    @Test
    void createRequestSuccess() {
        // given
        CreateEmployeeOrganizationRequestResponseDto dto =
                new CreateEmployeeOrganizationRequestResponseDto();
        dto.setEmployeeUsername("user");
        dto.setOrganizationId(1);

        EmployeeResponseDto employee = EmployeeResponseDto.builder()
                .id(10)
                .organizationId(null)
                .build();

        EmployeeOrganizationRequest entity =
                EmployeeOrganizationRequest.builder().build();

        given(employeeService.getEmployeeByUsername("user"))
                .willReturn(employee);
        given(employeeOrganizationRequestRepository
                .findByEmployeeIdAndOrganizationId(10, 1))
                .willReturn(null);
        given(employeeOrganizationRequestMapper.toEntity(dto))
                .willReturn(entity);

        // when
        requestService.createRequest(dto);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(1);
        verify(employeeOrganizationRequestRepository)
                .save(entity);
    }

    @Test
    void createRequestAlreadyHasPendingRequest() {
        // given
        CreateEmployeeOrganizationRequestResponseDto dto = new CreateEmployeeOrganizationRequestResponseDto();
        dto.setEmployeeUsername("user");
        dto.setOrganizationId(1);

        EmployeeResponseDto employee = EmployeeResponseDto.builder()
                .id(10)
                .organizationId(null)
                .build();

        EmployeeOrganizationRequest existing = EmployeeOrganizationRequest.builder()
                .status("pending")
                .build();

        given(employeeService.getEmployeeByUsername("user"))
                .willReturn(employee);
        given(employeeOrganizationRequestRepository.findByEmployeeIdAndOrganizationId(10, 1))
                .willReturn(existing);

        // then
        assertThrows(EmployeeAlreadyHasRequest.class,
                () -> requestService.createRequest(dto));
    }

    @Test
    void createRequestEmployeeAlreadyInOrganization() {
        // given
        CreateEmployeeOrganizationRequestResponseDto dto = new CreateEmployeeOrganizationRequestResponseDto();
        dto.setEmployeeUsername("user");
        dto.setOrganizationId(1);

        EmployeeResponseDto employee = EmployeeResponseDto.builder()
                .id(10)
                .organizationId(1) // already in this org
                .build();

        given(employeeService.getEmployeeByUsername("user"))
                .willReturn(employee);
        given(employeeOrganizationRequestRepository.findByEmployeeIdAndOrganizationId(10, 1))
                .willReturn(null);

        // then
        assertThrows(EmployeeAlreadyInThisOrganization.class,
                () -> requestService.createRequest(dto));
    }

    /* -----------------------------------------
       updateStatus
     ----------------------------------------- */

    @Test
    void updateStatusSuccess() {
        // given
        UpdateEmployeeOrganizationRequestResponseDto dto = new UpdateEmployeeOrganizationRequestResponseDto();
        dto.setId(1);
        dto.setNewStatus("approved");

        EmployeeOrganizationRequest entity = EmployeeOrganizationRequest.builder()
                .id(1)
                .status("pending")
                .build();

        given(employeeOrganizationRequestRepository.findById(1))
                .willReturn(Optional.of(entity));

        // when
        requestService.updateStatus(dto);

        // then
        assertEquals("approved", entity.getStatus());
        verify(employeeOrganizationRequestRepository).save(entity);
    }

    @Test
    void updateStatusRequestNotFound() {
        // given
        UpdateEmployeeOrganizationRequestResponseDto dto = new UpdateEmployeeOrganizationRequestResponseDto();
        dto.setId(1);
        dto.setNewStatus("approved");

        given(employeeOrganizationRequestRepository.findById(1))
                .willReturn(Optional.empty());

        // then
        assertThrows(EntityNotFoundException.class,
                () -> requestService.updateStatus(dto));
    }
}
