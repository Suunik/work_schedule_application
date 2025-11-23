package ee.taltech.iti0302.service;

import java.util.List;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.schedule.ScheduleResponseDto;
import ee.taltech.iti0302.mapper.ScheduleMapper;
import ee.taltech.iti0302.repository.schedule.Schedule;
import ee.taltech.iti0302.repository.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final ScheduleMapper scheduleMapper;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Schedule not found";
    
    public List<ScheduleResponseDto> getSchedulesFromOrganization(Integer organizationId) {
        List<Schedule> schedules = scheduleRepository.findByOrganizationId(organizationId);

        return scheduleMapper.mapToDto(schedules);
    }

    public boolean postSchedule(ScheduleResponseDto request) {
        scheduleRepository.save(scheduleMapper.toEntity(request));
        return true;
    }

    public void deleteSchedule(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        scheduleRepository.delete(schedule);
    }

    public void updateSchedule(Integer id, ScheduleResponseDto updates) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        scheduleMapper.updateEntityFromDto(updates, schedule);
        scheduleRepository.save(schedule);
    }
    
}
