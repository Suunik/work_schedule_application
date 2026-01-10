package ee.taltech.iti0302.controller.employee;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object for updating employee info")
public class EmployeeUpdateDto {
    @Schema(description = "Name of the employee", example = "John Doe")
    @Pattern(regexp = "^.*\\s+.*$", message = "Name must contain at least one space")
    private String name;
    @Schema(description = "Employees username", example = "JohnDoe123")
    @Size(min = 3, max = 20, message = "Username must be 3-20 characters")
    @Pattern(regexp = "[a-zõäöüA-ZÕÄÖÜ0-9_]+$", message = "Username can only contain letters, numbers and underscores")
    private String username;
    @Schema(description = "Employees encrypted password", example = "221grfdsgyaidygh21")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[a-zõäöü])(?=.*[A-ZÕÄÖÜ])(?=.*\\d).*$",
            message = "Password needs uppercase, lowercase and number")
    private String password;
}
