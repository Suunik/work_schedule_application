package ee.taltech.iti0302.mapper;

import ee.taltech.iti0302.controller.employee.CreateEmployeeRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.repository.employee.Employee;

import java.util.List;
import java.util.Optional;

@Mapper(componentModel = "spring",
unmappedTargetPolicy = ReportingPolicy.IGNORE,
nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EmployeeMapper {
    
    EmployeeResponseDto mapToDto(Employee employee);
    Employee toEntity(EmployeeResponseDto employee);
    List<EmployeeResponseDto> mapToDto(List<Employee> employees);
    EmployeeResponseDto mapToDto(Optional<Employee> employee);
    Employee toEntity(CreateEmployeeRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(EmployeeResponseDto dto, @MappingTarget Employee entity);
}
