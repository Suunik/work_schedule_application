package ee.taltech.iti0302.unit;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.controller.schedule.ScheduleResponseDto;
import ee.taltech.iti0302.exception.TimeException;
import ee.taltech.iti0302.mapper.ScheduleMapper;
import ee.taltech.iti0302.repository.schedule.Schedule;
import ee.taltech.iti0302.repository.schedule.ScheduleRepository;
import ee.taltech.iti0302.repository.shift.ShiftRepository;
import ee.taltech.iti0302.service.ScheduleService;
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
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    ShiftRepository shiftRepository;

    @Mock
    private ScheduleMapper scheduleMapper;

    @Mock
    private AuthenticationCheck authenticationCheck;

    @InjectMocks
    private ScheduleService scheduleService;

    @Test
    void getSchedulesFromOrganizationSuccess() {
        // given
        Schedule schedule = new Schedule();
        schedule.setOrganizationId(1);

        given(scheduleRepository.findByOrganizationId(1))
                .willReturn(List.of(schedule));

        given(scheduleMapper.mapToDto(List.of(schedule)))
                .willReturn(List.of(new ScheduleResponseDto()));

        // when
        List<ScheduleResponseDto> result =
                scheduleService.getSchedulesFromOrganization(1);

        // then
        assertEquals(1, result.size());
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(1);
    }

    @Test
    void getScheduleSuccess() {
        // given
        Integer scheduleId = 1;
        Integer organizationId = 2;

        Schedule schedule = new Schedule();
        schedule.setId(scheduleId);
        schedule.setOrganizationId(organizationId);

        ScheduleResponseDto responseDto = new ScheduleResponseDto();

        given(scheduleRepository.findById(scheduleId))
                .willReturn(Optional.of(schedule));

        given(scheduleMapper.mapToDto(schedule))
                .willReturn(responseDto);

        // when
        ScheduleResponseDto result = scheduleService.getSchedule(scheduleId);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(organizationId);

        verify(scheduleRepository)
                .findById(scheduleId);

        verify(scheduleMapper)
                .mapToDto(schedule);

        assertEquals(responseDto, result);
    }

    @Test
    void postScheduleSuccess() {
        // given
        ScheduleResponseDto dto = new ScheduleResponseDto();
        dto.setOrganizationId(1);
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusHours(2));

        Schedule entity = new Schedule();

        given(scheduleMapper.toEntity(dto))
                .willReturn(entity);

        // when
        boolean result = scheduleService.postSchedule(dto);

        // then
        assertTrue(result);
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(1);
        verify(scheduleRepository).save(entity);
    }

    @Test
    void postScheduleEndBeforeStartThrowsException() {
        // given
        ScheduleResponseDto dto = new ScheduleResponseDto();
        dto.setOrganizationId(1);
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().minusHours(1));

        // when + then
        assertThrows(TimeException.class,
                () -> scheduleService.postSchedule(dto));
    }

    @Test
    void deleteScheduleSuccess() {
        // given
        Schedule schedule = new Schedule();
        schedule.setId(1);
        schedule.setOrganizationId(2);

        given(scheduleRepository.findById(1))
                .willReturn(Optional.of(schedule));

        // when
        scheduleService.deleteSchedule(1);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(2);

        verify(shiftRepository)
                .deleteByScheduleId(1);
        verify(scheduleRepository).delete(schedule);
    }

    @Test
    void deleteScheduleNotFoundThrowsException() {
        // given
        given(scheduleRepository.findById(1))
                .willReturn(Optional.empty());

        // when + then
        assertThrows(EntityNotFoundException.class,
                () -> scheduleService.deleteSchedule(1));
    }

    @Test
    void updateScheduleSuccess() {
        // given
        Schedule schedule = new Schedule();
        schedule.setId(1);
        schedule.setOrganizationId(3);

        ScheduleResponseDto dto = new ScheduleResponseDto();

        given(scheduleRepository.findById(1))
                .willReturn(Optional.of(schedule));

        // when
        scheduleService.updateSchedule(1, dto);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForOrganizationEndpoints(3);
        verify(scheduleMapper)
                .updateEntityFromDto(dto, schedule);
        verify(scheduleRepository).save(schedule);
    }

    @Test
    void updateScheduleNotFoundThrowsException() {
        // given
        Integer id = 1;
        ScheduleResponseDto dto = new ScheduleResponseDto();

        given(scheduleRepository.findById(id)).willReturn(Optional.empty());

        // when + then
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> scheduleService.updateSchedule(id, dto)
        );

        // optional: verify the exception message if your service sets one
        assertNotNull(exception.getMessage());
    }
}
