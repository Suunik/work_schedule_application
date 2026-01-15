package ee.taltech.iti0302.unit;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.controller.work_exemption.WorkExemptionResponseDto;
import ee.taltech.iti0302.mapper.WorkExemptionMapper;
import ee.taltech.iti0302.repository.work_exemption.WorkExemption;
import ee.taltech.iti0302.repository.work_exemption.WorkExemptionRepository;
import ee.taltech.iti0302.service.WorkExemptionService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkExemptionServiceTest {

    @Mock
    private WorkExemptionRepository workExemptionRepository;

    @Mock
    private WorkExemptionMapper workExemptionMapper;

    @Mock
    private AuthenticationCheck authenticationCheck;

    @InjectMocks
    private WorkExemptionService workExemptionService;

    /* -------------------- getEmployeeWorkExemptions -------------------- */

    @Test
    void getEmployeeWorkExemptionsSuccess() {
        // given
        WorkExemption exemption = new WorkExemption();
        exemption.setEmployeeId(1);

        when(workExemptionRepository.findByEmployeeId(1))
                .thenReturn(List.of(exemption));
        when(workExemptionMapper.mapToDto(List.of(exemption)))
                .thenReturn(List.of(new WorkExemptionResponseDto()));

        // when
        List<WorkExemptionResponseDto> result =
                workExemptionService.getEmployeeWorkExemptions(1);

        // then
        assertEquals(1, result.size());
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(1);
    }

    /* -------------------- postWorkExemption -------------------- */

    @Test
    void postWorkExemptionSuccess() {
        // given
        WorkExemptionResponseDto dto = new WorkExemptionResponseDto();
        dto.setEmployeeId(1);
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusHours(2));
        dto.setExemptionReason("Sick");

        WorkExemption entity = new WorkExemption();

        when(workExemptionMapper.toEntity(dto))
                .thenReturn(entity);

        // when
        boolean result = workExemptionService.postWorkExemption(dto);

        // then
        assertTrue(result);
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(1);
        verify(workExemptionRepository).save(entity);
    }

    /* -------------------- deleteWorkExemption -------------------- */

    @Test
    void deleteWorkExemptionSuccess() {
        // given
        WorkExemption exemption = new WorkExemption();
        exemption.setId(1);
        exemption.setEmployeeId(5);

        when(workExemptionRepository.findById(1))
                .thenReturn(Optional.of(exemption));

        // when
        workExemptionService.deleteWorkExemption(1);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(5);
        verify(workExemptionRepository).delete(exemption);
    }

    @Test
    void deleteWorkExemptionNotFoundThrowsException() {
        // given
        when(workExemptionRepository.findById(1))
                .thenReturn(Optional.empty());

        // when + then
        assertThrows(EntityNotFoundException.class,
                () -> workExemptionService.deleteWorkExemption(1));
    }

    /* -------------------- updateWorkExemption -------------------- */

    @Test
    void updateWorkExemptionSuccess() {
        // given
        WorkExemption exemption = new WorkExemption();
        exemption.setId(1);
        exemption.setEmployeeId(3);

        WorkExemptionResponseDto dto = new WorkExemptionResponseDto();
        dto.setExemptionReason("Vacation");

        when(workExemptionRepository.findById(1))
                .thenReturn(Optional.of(exemption));

        // when
        workExemptionService.updateWorkExemption(1, dto);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(3);
        verify(workExemptionMapper)
                .updateEntityFromDto(dto, exemption);
        verify(workExemptionRepository).save(exemption);
    }

    @Test
    void updateWorkExemptionNotFoundThrowsException() {
        // given
        Integer id = 1;
        WorkExemptionResponseDto dto = new WorkExemptionResponseDto();

        when(workExemptionRepository.findById(id)).thenReturn(Optional.empty());

        // when + then
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> workExemptionService.updateWorkExemption(id, dto)
        );

        assertNotNull(exception.getMessage());
    }
}
