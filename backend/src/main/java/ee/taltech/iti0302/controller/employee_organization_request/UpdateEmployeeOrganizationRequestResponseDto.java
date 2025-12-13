package ee.taltech.iti0302.controller.employee_organization_request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object for updating the status of the request")
public class UpdateEmployeeOrganizationRequestResponseDto {
    @Schema(description = "Id of the request", example = "1")
    private Integer id;
    @Schema(description = "New status of the request", example = "active")
    private String newStatus;
}
