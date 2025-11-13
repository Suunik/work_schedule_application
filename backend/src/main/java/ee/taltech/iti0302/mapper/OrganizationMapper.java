package ee.taltech.iti0302.mapper;

import java.util.List;
import java.util.Optional;

import ee.taltech.iti0302.controller.employee.CreateEmployeeRequest;
import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.controller.organization.CreateOrganizationRequest;
import ee.taltech.iti0302.repository.employee.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import ee.taltech.iti0302.controller.organization.OrganizationResponseDto;
import ee.taltech.iti0302.repository.organization.Organization;

@Mapper(componentModel = "spring", 
unmappedTargetPolicy = ReportingPolicy.IGNORE,
nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface OrganizationMapper {
    OrganizationResponseDto mapToDto(Organization organization);
    List<OrganizationResponseDto> mapToDto(List<Organization> organizations);
    Organization toEntity(OrganizationResponseDto organization);
    OrganizationResponseDto mapToDto(Optional<Organization> organization);
    Organization toEntity(CreateOrganizationRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(OrganizationResponseDto dto, @MappingTarget Organization entity);
}
