package ee.taltech.iti0302.unit;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.controller.shift.ShiftResponseDto;
import ee.taltech.iti0302.exception.TimeException;
import ee.taltech.iti0302.mapper.ShiftMapper;
import ee.taltech.iti0302.repository.schedule.Schedule;
import ee.taltech.iti0302.repository.schedule.ScheduleRepository;
import ee.taltech.iti0302.repository.shift.Shift;
import ee.taltech.iti0302.repository.shift.ShiftRepository;
import ee.taltech.iti0302.service.ShiftService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private ShiftMapper shiftMapper;

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private AuthenticationCheck authenticationCheck;

    @InjectMocks
    private ShiftService shiftService;

    /* -------------------- getShiftsByEmployeeId -------------------- */

    @Test
    void getShiftsByEmployeeIdSuccess() {
        Shift shift = new Shift();
        shift.setEmployeeId(1);

        when(shiftRepository.findByEmployeeId(1))
                .thenReturn(List.of(shift));
        when(shiftMapper.mapToDto(List.of(shift)))
                .thenReturn(List.of(new ShiftResponseDto()));

        List<ShiftResponseDto> result =
                shiftService.getShiftsByEmployeeId(1);

        assertEquals(1, result.size());
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(1);
    }

    /* -------------------- getShiftsByScheduleId -------------------- */

    @Test
    void getShiftsByScheduleIdSuccess() {
        Shift shift = new Shift();
        shift.setEmployeeId(5);
        shift.setScheduleId(10);

        when(shiftRepository.findByScheduleId(10))
                .thenReturn(List.of(shift));
        when(shiftMapper.mapToDto(List.of(shift)))
                .thenReturn(List.of(new ShiftResponseDto()));

        List<ShiftResponseDto> result =
                shiftService.getShiftsByScheduleId(10);

        assertEquals(1, result.size());
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(5);
    }

    /* -------------------- postShift -------------------- */

    @Test
    void postShiftSuccess() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(2);

        ShiftResponseDto dto = new ShiftResponseDto();
        dto.setEmployeeId(1);
        dto.setScheduleId(2);
        dto.setStartTime(start);
        dto.setEndTime(end);

        Schedule schedule = new Schedule();
        schedule.setStartTime(start.minusHours(1));
        schedule.setEndTime(end.plusHours(1));

        Shift entity = new Shift();

        when(scheduleRepository.findById(2))
                .thenReturn(Optional.of(schedule));

        when(shiftRepository.count(
                org.mockito.ArgumentMatchers.<Specification<Shift>>any()
        )).thenReturn(0L);

        when(shiftMapper.toEntity(dto))
                .thenReturn(entity);

        boolean result = shiftService.postShift(dto);

        assertTrue(result);
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(1);
        verify(shiftRepository).save(entity);
    }

    @Test
    void postShiftOutsideScheduleThrowsException() {
        ShiftResponseDto dto = new ShiftResponseDto();
        dto.setEmployeeId(1);
        dto.setScheduleId(2);
        dto.setStartTime(LocalDateTime.now().minusHours(5));
        dto.setEndTime(LocalDateTime.now().minusHours(4));

        Schedule schedule = new Schedule();
        schedule.setStartTime(LocalDateTime.now());
        schedule.setEndTime(LocalDateTime.now().plusHours(2));

        when(scheduleRepository.findById(2))
                .thenReturn(Optional.of(schedule));

        assertThrows(TimeException.class,
                () -> shiftService.postShift(dto));
    }

    @Test
    void postShiftEndBeforeStartThrowsException() {
        ShiftResponseDto dto = new ShiftResponseDto();
        dto.setEmployeeId(1);
        dto.setScheduleId(2);
        dto.setStartTime(LocalDateTime.now().plusHours(2));
        dto.setEndTime(LocalDateTime.now().plusHours(1));

        Schedule schedule = new Schedule();
        schedule.setStartTime(LocalDateTime.now());
        schedule.setEndTime(LocalDateTime.now().plusHours(5));

        when(scheduleRepository.findById(2))
                .thenReturn(Optional.of(schedule));

        assertThrows(TimeException.class,
                () -> shiftService.postShift(dto));
    }

    @Test
    void postShiftOverlapExistsThrowsException() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(2);

        ShiftResponseDto dto = new ShiftResponseDto();
        dto.setEmployeeId(1);
        dto.setScheduleId(2);
        dto.setStartTime(start);
        dto.setEndTime(end);

        Schedule schedule = new Schedule();
        schedule.setStartTime(start.minusHours(1));
        schedule.setEndTime(end.plusHours(1));

        when(scheduleRepository.findById(2))
                .thenReturn(Optional.of(schedule));

        when(shiftRepository.count(
                org.mockito.ArgumentMatchers.<Specification<Shift>>any()
        )).thenReturn(1L);

        assertThrows(TimeException.class,
                () -> shiftService.postShift(dto));
    }

    /* -------------------- deleteShift -------------------- */

    @Test
    void deleteShiftSuccess() {
        Shift shift = new Shift();
        shift.setId(1);
        shift.setEmployeeId(9);

        when(shiftRepository.findById(1))
                .thenReturn(Optional.of(shift));

        shiftService.deleteShift(1);

        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(9);
        verify(shiftRepository).delete(shift);
    }

    @Test
    void deleteShiftNotFoundThrowsException() {
        when(shiftRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> shiftService.deleteShift(1));
    }

    /* -------------------- updateShift -------------------- */

    @Test
    void updateShiftSuccess() {
        Shift shift = new Shift();
        shift.setId(1);
        shift.setEmployeeId(3);

        ShiftResponseDto dto = new ShiftResponseDto();

        when(shiftRepository.findById(1))
                .thenReturn(Optional.of(shift));

        shiftService.updateShift(1, dto);

        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(3);
        verify(shiftMapper)
                .updateEntityFromDto(dto, shift);
        verify(shiftRepository).save(shift);
    }

    /* -------------------- getFutureShiftsByEmployeeId -------------------- */

    @Test
    void getFutureShiftsByEmployeeIdSuccess() {
        Shift shift = new Shift();
        shift.setEmployeeId(4);

        when(shiftRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<Shift>>any()
        )).thenReturn(List.of(shift));

        when(shiftMapper.mapToDto(List.of(shift)))
                .thenReturn(List.of(new ShiftResponseDto()));

        List<ShiftResponseDto> result =
                shiftService.getFutureShiftsByEmployeeId(4);

        assertEquals(1, result.size());
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(4);
    }
}
