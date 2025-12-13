package ee.taltech.iti0302.controller.employee_organization_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object for organizations request for employee to join the organization")
public class CreateEmployeeOrganizationRequestResponseDto {
    @Schema(description = "Id of the requester organization", example = "1")
    private Integer organizationId;
    @Schema(description = "Username of the request receiving employee", example = "1")
    private String employeeUsername;
}
