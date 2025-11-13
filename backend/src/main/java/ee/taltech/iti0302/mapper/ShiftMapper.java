package ee.taltech.iti0302.mapper;

import ee.taltech.iti0302.controller.shift.ShiftResponseDto;
import ee.taltech.iti0302.repository.shift.Shift;
import org.mapstruct.*;

import java.util.List;


@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ShiftMapper {
    Shift toEntity(ShiftResponseDto shiftResponseDto);
    List<ShiftResponseDto> mapToDto(List<Shift> shifts);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(ShiftResponseDto dto, @MappingTarget Shift entity);
}

