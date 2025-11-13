package ee.taltech.iti0302.controller.organization;

import lombok.Data;

@Data
public class CreateOrganizationRequest {
    private String name;
    private String password;
    private String address;
}
