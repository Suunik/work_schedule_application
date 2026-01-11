package ee.taltech.iti0302.repository.employee;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter
@ToString
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private Integer organizationId;
    private String username;
    private String password;
}
