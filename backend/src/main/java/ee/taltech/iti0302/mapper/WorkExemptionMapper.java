package ee.taltech.iti0302.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import ee.taltech.iti0302.controller.work_exemption.WorkExemptionResponseDto;
import ee.taltech.iti0302.repository.work_exemption.WorkExemption;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE,
nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WorkExemptionMapper {
    WorkExemptionResponseDto mapToDto(WorkExemption exemption);
    WorkExemption toEntity(WorkExemptionResponseDto exemption);
    List<WorkExemptionResponseDto> mapToDto(List<WorkExemption> exemptions);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(WorkExemptionResponseDto dto, @MappingTarget WorkExemption entity);
    
}
