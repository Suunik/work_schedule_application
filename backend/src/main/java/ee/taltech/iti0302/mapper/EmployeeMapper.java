package ee.taltech.iti0302.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import ee.taltech.iti0302.controller.EmployeeResponseDto;
import ee.taltech.iti0302.repository.Employee;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmployeeMapper {
    EmployeeResponseDto mapToDto(Employee employee);
    Employee toEntity(EmployeeResponseDto employee);
}
