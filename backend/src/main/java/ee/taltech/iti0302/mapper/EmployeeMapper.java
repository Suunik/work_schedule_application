package ee.taltech.iti0302.mapper;

import ee.taltech.iti0302.controller.employee.CreateEmployeeRequest;
import ee.taltech.iti0302.controller.employee.EmployeeOrganizationIdUpdateDto;
import ee.taltech.iti0302.controller.employee.EmployeeUpdateDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.repository.employee.Employee;

import java.util.List;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE,
nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EmployeeMapper {
    
    EmployeeResponseDto mapToDto(Employee employee);
    Employee toEntity(EmployeeResponseDto employee);
    List<EmployeeResponseDto> mapToDto(List<Employee> employees);
    Employee toEntity(CreateEmployeeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    void updateEntityFromDto(EmployeeUpdateDto dto, @MappingTarget Employee entity);

    void updateEntityFromDto(EmployeeOrganizationIdUpdateDto dto, @MappingTarget Employee entity);
}
