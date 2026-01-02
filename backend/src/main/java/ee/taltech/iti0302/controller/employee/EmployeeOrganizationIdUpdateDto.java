package ee.taltech.iti0302.controller.employee;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object for updating employee organization ID")
public class EmployeeOrganizationIdUpdateDto {
    @Schema(description = "Id of the organization the employee is working for", example = "1")
    private Integer organizationId;
}
