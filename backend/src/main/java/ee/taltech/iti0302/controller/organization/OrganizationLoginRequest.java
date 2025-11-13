package ee.taltech.iti0302.controller.organization;

import lombok.Data;

@Data
public class OrganizationLoginRequest {
    private String name;
    private String password;
}
