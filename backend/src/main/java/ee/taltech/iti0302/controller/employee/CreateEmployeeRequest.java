package ee.taltech.iti0302.controller.employee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateEmployeeRequest {
    @NotBlank(message = "Name is required")
    @Pattern(regexp = "^.*\\s+.*$", message = "Name must contain at least one space")
    private String name;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be 3-20 characters")
    @Pattern(regexp = "[a-zõäöüA-ZÕÄÖÜ0-9_]+$", message = "Username can only contain letters, numbers and underscores")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[a-zõäöü])(?=.*[A-ZÕÄÖÜ])(?=.*\\d).*$",
            message = "Password needs uppercase, lowercase and number")
    private String password;
}
