package ee.taltech.iti0302.controller.employee;

import lombok.Data;

@Data
public class CreateEmployeeRequest {
    private String name;
    private String username;
    private String password;
}
