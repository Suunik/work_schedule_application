package ee.taltech.iti0302.controller.employee;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Data Transfer Object for Employee information")
public class EmployeeResponseDto {
    @Schema(description = "Id of the employee", example = "1")
    private Integer id;
    @Schema(description = "Name of the employee", example = "John Doe")
    private String name;
    @Schema(description = "Id of the organization the employee is working for", example = "1")
    private Integer organizationId;
    @Schema(description = "Employees username", example = "JohnDoe123")
    private String username;
    @Schema(description = "Employees encrypted password", example = "221grfdsgyaidygh21")
    private String password;
}
