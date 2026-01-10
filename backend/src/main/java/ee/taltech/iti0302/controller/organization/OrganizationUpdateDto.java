package ee.taltech.iti0302.controller.organization;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO for updating organization info")
public class OrganizationUpdateDto {

    @Schema(description = "Name of the organization", example = "MainOrg Ltd")
    private String name;

    @Schema(description = "Address of the organization", example = "Man road 2")
    @Size(min = 5, message = "Address must be at least 5 characters")
    private String address;

    @Schema(description = "New password of the organization", example = "1qerghds12d")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(
        regexp = "^(?=.*[a-zõäöü])(?=.*[A-ZÕÄÖÜ])(?=.*\\d).*$",
        message = "Password needs uppercase, lowercase and number"
    )
    private String password;
}