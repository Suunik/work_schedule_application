package ee.taltech.iti0302.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import ee.taltech.iti0302.controller.schedule.ScheduleResponseDto;
import ee.taltech.iti0302.repository.schedule.Schedule;

import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE,
nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ScheduleMapper {
    Schedule toEntity(ScheduleResponseDto schedule);
    List<ScheduleResponseDto> mapToDto(List<Schedule> schedules);
    ScheduleResponseDto mapToDto(Schedule schedule);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(ScheduleResponseDto dto, @MappingTarget Schedule entity);
    
}
