package ee.taltech.iti0302.controller.employee;

import lombok.Data;

@Data
public class EmployeeResponseDto {
    private Integer id;
    private String name;
    private Integer organizationId;  
    private String username;
    private String password;
}
