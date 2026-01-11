package ee.taltech.iti0302.controller.employee_organization_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Data Transfer Object for Organizations request for employee information")
public class EmployeeOrganizationRequestResponseDto {
    @Schema(description = "Id of request", example = "1")
    private Integer id;
    @Schema(description = "Id of the requester organization", example = "1")
    private String organizationId;
    @Schema(description = "Id of the request receiving employee", example = "1")
    private Integer employeeId;
    @Schema(description = "status of the request", example = "pending")
    private String status;
}
