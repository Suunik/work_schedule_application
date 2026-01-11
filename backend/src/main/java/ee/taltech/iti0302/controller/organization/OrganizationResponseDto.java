package ee.taltech.iti0302.controller.organization;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Data Transfer Object for Organization information")
public class OrganizationResponseDto {
    @Schema(description = "Id of the organization", example = "1")
    private Integer id;
    @Schema(description = "Name of the organization", example = "MainOrg Ltd")
    private String name;
    @Schema(description = "Address of the organization", example = "Man road 2")
    private String address;
    @Schema(description = "Encrypted password of the organization", example = "1qerghds12d")
    private String password;
}
