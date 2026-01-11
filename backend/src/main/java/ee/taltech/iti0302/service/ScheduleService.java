package ee.taltech.iti0302.service;

import java.time.LocalDateTime;
import java.util.List;

import ee.taltech.iti0302.config.AuthenticationCheck;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.schedule.ScheduleResponseDto;
import ee.taltech.iti0302.exception.TimeException;
import ee.taltech.iti0302.mapper.ScheduleMapper;
import ee.taltech.iti0302.repository.schedule.Schedule;
import ee.taltech.iti0302.repository.schedule.ScheduleRepository;
import ee.taltech.iti0302.repository.shift.ShiftRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final ShiftRepository shiftRepository;
    private final ScheduleMapper scheduleMapper;
    private final AuthenticationCheck authenticationCheck;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Schedule not found";
    
    public ScheduleResponseDto getSchedule(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        authenticationCheck.checkAuthenticationForOrganizationEndpoints(schedule.getOrganizationId());

        return scheduleMapper.mapToDto(schedule);
    }

    public List<ScheduleResponseDto> getSchedulesFromOrganization(Integer organizationId) {
        authenticationCheck.checkAuthenticationForOrganizationEndpoints(organizationId);
        List<Schedule> schedules = scheduleRepository.findByOrganizationId(organizationId);

        return scheduleMapper.mapToDto(schedules);
    }

    public boolean postSchedule(ScheduleResponseDto request) {
        authenticationCheck.checkAuthenticationForOrganizationEndpoints(request.getOrganizationId());
        
        LocalDateTime scheduleStart = request.getStartTime();
        LocalDateTime scheduleEnd = request.getEndTime();

        if (!scheduleEnd.isAfter(scheduleStart)) {
            throw new TimeException("Schedule end time must be after start time");
        }

        scheduleRepository.save(scheduleMapper.toEntity(request));
        return true;
    }

    public void deleteSchedule(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        authenticationCheck.checkAuthenticationForOrganizationEndpoints(schedule.getOrganizationId());

        shiftRepository.deleteByScheduleId(id); // delete all shifts in the schedule aswell

        scheduleRepository.delete(schedule);
    }

    public void updateSchedule(Integer id, ScheduleResponseDto updates) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        authenticationCheck.checkAuthenticationForOrganizationEndpoints(schedule.getOrganizationId());
        scheduleMapper.updateEntityFromDto(updates, schedule);
        scheduleRepository.save(schedule);
    }
    
}
