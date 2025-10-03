package ee.taltech.iti0302.repository;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter @Setter
@ToString
public class Employee {
    @Id
    private Integer id;
    private String name;
    private Integer organizationId;
    private String username;
    private String password;
}
