package ee.taltech.iti0302.unit;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.config.LoginResponse;
import ee.taltech.iti0302.controller.employee.*;
import ee.taltech.iti0302.exception.EntityExistsException;
import ee.taltech.iti0302.exception.WrongLoginCredentialsException;
import ee.taltech.iti0302.mapper.EmployeeMapper;
import ee.taltech.iti0302.repository.employee.Employee;
import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import ee.taltech.iti0302.service.EmployeeService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationCheck authenticationCheck;

    @InjectMocks
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        SecretKey realKey = new SecretKeySpec(
                "this-is-a-very-secure-test-key-with-32-bytes!".getBytes(),
                "HmacSHA256"
        );

        employeeService = new EmployeeService(
                employeeRepository,
                employeeMapper,
                passwordEncoder,
                authenticationCheck,
                realKey
        );
    }

    /* -----------------------------------------
       getEmployee
     ----------------------------------------- */

    @Test
    void getEmployeeSuccess() {
        // given
        Employee employee = Employee.builder()
                .id(1)
                .name("Siim Teras")
                .organizationId(1)
                .build();

        EmployeeResponseDto expected = EmployeeResponseDto.builder()
                .id(1)
                .name("Siim Teras")
                .organizationId(1)
                .build();

        given(employeeRepository.findById(1))
                .willReturn(Optional.of(employee));
        given(employeeMapper.mapToDto(employee))
                .willReturn(expected);

        // when
        EmployeeResponseDto result = employeeService.getEmployee(1);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(1);
        assertEquals(expected, result);
    }

    @Test
    void getEmployeeNotFound() {
        // given
        given(employeeRepository.findById(1))
                .willReturn(Optional.empty());

        // then
        assertThrows(EntityNotFoundException.class,
                () -> employeeService.getEmployee(1));
    }

    /* -----------------------------------------
       deleteEmployee
     ----------------------------------------- */

    @Test
    void deleteEmployeeSuccess() {
        // given
        Employee employee = Employee.builder()
                .id(1)
                .build();

        given(employeeRepository.findById(1))
                .willReturn(Optional.of(employee));

        // when
        employeeService.deleteEmployee(1);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeEndpoints(1);
        verify(employeeRepository)
                .delete(employee);
    }

    /* -----------------------------------------
       getEmployees
     ----------------------------------------- */

    @Test
    void getEmployeesWithOrganizationId() {
        // given
        Integer orgId = 42;
        Employee employee = Employee.builder().id(1).organizationId(orgId).build();
        EmployeeResponseDto dto = EmployeeResponseDto.builder().id(1).organizationId(orgId).build();

        given(employeeRepository.findAll(any(Specification.class)))
                .willReturn(List.of(employee));
        given(employeeMapper.mapToDto(List.of(employee)))
                .willReturn(List.of(dto));

        // when
        List<EmployeeResponseDto> result = employeeService.getEmployees(orgId);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
        verify(authenticationCheck).checkAuthenticationForOrganizationEndpoints(orgId);
        verify(employeeRepository).findAll(any(Specification.class));
        verify(employeeMapper).mapToDto(List.of(employee));
    }

    @Test
    void getEmployeesWithoutOrganizationId() {
        // given
        given(employeeRepository.findAll())
                .willReturn(List.of());
        given(employeeMapper.mapToDto(anyList()))
                .willReturn(List.of());

        // when
        List<EmployeeResponseDto> result =
                employeeService.getEmployees(null);

        // then
        assertTrue(result.isEmpty());
    }

    /* -----------------------------------------
       updateEmployee
     ----------------------------------------- */

    @Test
    void updateEmployeeWithPassword() {
        // given
        Employee employee = Employee.builder()
                .id(1)
                .build();

        EmployeeUpdateDto dto = new EmployeeUpdateDto();
        dto.setPassword("newPassword");

        given(employeeRepository.findById(1))
                .willReturn(Optional.of(employee));
        given(passwordEncoder.encode("newPassword"))
                .willReturn("encoded");

        // when
        employeeService.updateEmployee(1, dto);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeEndpoints(1);
        verify(employeeMapper)
                .updateEntityFromDto(dto, employee);
        verify(employeeRepository)
                .save(employee);
        assertEquals("encoded", employee.getPassword());
    }

    /* -----------------------------------------
       updateEmployeeOrganizationId
     ----------------------------------------- */

    @Test
    void updateEmployeeOrganizationIdSuccess() {
        // given
        Employee employee = Employee.builder()
                .id(1)
                .build();

        EmployeeOrganizationIdUpdateDto dto =
                new EmployeeOrganizationIdUpdateDto();
        dto.setOrganizationId(2);

        given(employeeRepository.findById(1))
                .willReturn(Optional.of(employee));

        // when
        employeeService.updateEmployeeOrganizationId(1, dto);

        // then
        verify(authenticationCheck)
                .checkAuthenticationForEmployeeAndOrganizationEndpoints(1);
        verify(employeeMapper)
                .updateEntityFromDto(dto, employee);
        verify(employeeRepository)
                .save(employee);
    }

    /* -----------------------------------------
       getEmployeeByUsername
     ----------------------------------------- */

    @Test
    void getEmployeeByUsernameSuccess() {
        // given
        Employee employee = Employee.builder()
                .id(5)
                .username("user")
                .build();

        EmployeeResponseDto dto = EmployeeResponseDto.builder()
                .id(5)
                .username("user")
                .build();

        given(employeeRepository.findByUsername("user"))
                .willReturn(Optional.of(employee));
        given(employeeMapper.mapToDto(employee))
                .willReturn(dto);

        // when
        EmployeeResponseDto result =
                employeeService.getEmployeeByUsername("user");

        // then
        assertEquals(dto, result);
    }

    /* -----------------------------------------
       createEmployee
     ----------------------------------------- */

    @Test
    void createEmployeeSuccess() {
        // given
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setPassword("pw");

        Employee employee = Employee.builder()
                .username("user")
                .build();

        given(employeeMapper.toEntity(request))
                .willReturn(employee);
        given(employeeRepository.findByUsername("user"))
                .willReturn(Optional.empty());
        given(passwordEncoder.encode("pw"))
                .willReturn("encoded");

        // when
        employeeService.createEmployee(request);

        // then
        verify(employeeRepository)
                .save(employee);
        assertEquals("encoded", employee.getPassword());
    }

    @Test
    void createEmployeeUsernameExists() {
        // given
        CreateEmployeeRequest request = new CreateEmployeeRequest();

        Employee employee = Employee.builder()
                .username("user")
                .build();

        given(employeeMapper.toEntity(request))
                .willReturn(employee);
        given(employeeRepository.findByUsername("user"))
                .willReturn(Optional.of(employee));

        // then
        assertThrows(EntityExistsException.class,
                () -> employeeService.createEmployee(request));
    }

    /* -----------------------------------------
       login
     ----------------------------------------- */

    @Test
    void loginSuccess() {
        // given
        Employee employee = Employee.builder()
                .id(1)
                .username("user")
                .password("encoded")
                .build();

        EmployeeLoginRequest request = new EmployeeLoginRequest();
        request.setUsername("user");
        request.setPassword("pw");

        given(employeeRepository.findByUsername("user"))
                .willReturn(Optional.of(employee));
        given(passwordEncoder.matches("pw", "encoded"))
                .willReturn(true);

        // when
        LoginResponse response =
                employeeService.login(request);

        // then
        assertNotNull(response.getToken());
    }

    @Test
    void loginWrongPassword() {
        // given
        Employee employee = Employee.builder()
                .password("encoded")
                .build();

        EmployeeLoginRequest request = new EmployeeLoginRequest();
        request.setUsername("user");
        request.setPassword("wrong");

        given(employeeRepository.findByUsername("user"))
                .willReturn(Optional.of(employee));
        given(passwordEncoder.matches(any(), any()))
                .willReturn(false);

        // then
        assertThrows(WrongLoginCredentialsException.class,
                () -> employeeService.login(request));
    }

    /* -----------------------------------------
       usernameToId
     ----------------------------------------- */

    @Test
    void usernameToIdSuccess() {
        // given
        Employee employee = Employee.builder()
                .id(10)
                .username("user")
                .build();

        given(employeeRepository.findByUsername("user"))
                .willReturn(Optional.of(employee));

        // when
        Integer id = employeeService.usernameToId("user");

        // then
        assertEquals(10, id);
    }
}
