package ee.taltech.iti0302.service;

import ee.taltech.iti0302.controller.employee.CreateEmployeeRequest;
import ee.taltech.iti0302.controller.employee.EmployeeLoginRequest;
import ee.taltech.iti0302.config.LoginResponse;
import io.jsonwebtoken.Jwts;
import jakarta.persistence.EntityNotFoundException;

import org.mapstruct.Named;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.exception.EntityExistsException;
import ee.taltech.iti0302.exception.WrongLoginCredentialsException;
import ee.taltech.iti0302.mapper.EmployeeMapper;
import ee.taltech.iti0302.repository.employee.Employee;
import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import ee.taltech.iti0302.repository.employee.EmployeeSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final OrganizationService organizationService;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;
    private final SecretKey key;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Employee not found";

    public EmployeeResponseDto getEmployee(Integer id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        
        return employeeMapper.mapToDto(employee);
    }

    public void deleteEmployee(Integer id, Authentication authentication) {
        checkOwner(id, authentication);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        employeeRepository.delete(employee);
    }

    public List<EmployeeResponseDto> getEmployees(Integer organizationId, Authentication authentication) {
        if (organizationId == null) {
            return employeeMapper.mapToDto(employeeRepository.findAll());
        }
        organizationService.checkOwner(organizationId, authentication);

        Specification<Employee> spec = EmployeeSpecifications.hasOrganizationId(organizationId);

        return employeeMapper.mapToDto(employeeRepository.findAll(spec));
    }

    public void updateEmployee(Integer id, EmployeeResponseDto updates, Authentication authentication) {
        checkOwner(id, authentication);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        updates.setPassword(passwordEncoder.encode(updates.getPassword()));

        employeeMapper.updateEntityFromDto(updates, employee);
        employeeRepository.save(employee);
    }

    public EmployeeResponseDto getEmployeeByUsername(String username) {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new EntityExistsException("Employee not found: " + username));
        return employeeMapper.mapToDto(employee);
    }

    @Transactional
    public void createEmployee(CreateEmployeeRequest request) {
        Employee employee = employeeMapper.toEntity(request);

        if (employeeRepository.findByUsername(employee.getUsername()).isPresent()) {
            throw new EntityExistsException();
        }

        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employeeRepository.save(employee);
    }

    public LoginResponse login(EmployeeLoginRequest request) {
        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(WrongLoginCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new WrongLoginCredentialsException();
        }

        String token = generateToken(employee);
        return new LoginResponse(token);
    }

    private String generateToken(Employee employee) {
        return Jwts.builder()
                .subject(employee.getUsername())
                .claims(Map.of(
                        "userId", employee.getId(),
                        "role", "employee"
                ))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(key)
                .compact();
    }

    @Named("usernameToId")
    public Integer usernameToId(String username) {
        return employeeRepository.findByUsername(username)
                .orElseThrow(() -> new EntityExistsException(ENTITYNOTFOUNDEXCEPTION))
                .getId();
    }

    protected void checkOwner(Integer id, Authentication authentication) {
        Integer loggedInId = getEmployeeByUsername(authentication.getName()).getId();
        if (!id.equals(loggedInId)) {
            throw new AccessDeniedException("Access denied!");
        }
    }
}
