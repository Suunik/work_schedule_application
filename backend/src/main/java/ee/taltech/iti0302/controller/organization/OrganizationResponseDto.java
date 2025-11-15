package ee.taltech.iti0302.controller.organization;

import lombok.Data;

@Data
public class OrganizationResponseDto {
    private Integer id;
    private String name;
    private String address;
    private String password;
}
