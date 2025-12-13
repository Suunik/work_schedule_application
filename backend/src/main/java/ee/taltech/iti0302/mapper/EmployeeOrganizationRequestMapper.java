package ee.taltech.iti0302.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import ee.taltech.iti0302.controller.employee_organization_request.CreateEmployeeOrganizationRequestResponseDto;
import ee.taltech.iti0302.controller.employee_organization_request.EmployeeOrganizationRequestResponseDto;
import ee.taltech.iti0302.repository.employee_organization_request.EmployeeOrganizationRequest;
import ee.taltech.iti0302.service.EmployeeService;

@Mapper(componentModel = "spring", uses = EmployeeService.class)
public interface EmployeeOrganizationRequestMapper {
    List<EmployeeOrganizationRequestResponseDto> mapToDto(List<EmployeeOrganizationRequest> requests);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "employeeId", source = "employeeUsername", qualifiedByName = "usernameToId")
    @Mapping(target = "organizationId", source = "organizationId")
    @Mapping(target = "status", constant = "pending")
    EmployeeOrganizationRequest toEntity(CreateEmployeeOrganizationRequestResponseDto dto);
}
