package ee.taltech.iti0302.service;

import ee.taltech.iti0302.controller.employee.CreateEmployeeRequest;
import ee.taltech.iti0302.controller.employee.EmployeeLoginRequest;
import ee.taltech.iti0302.config.LoginResponse;
import io.jsonwebtoken.Jwts;
import org.springframework.context.ApplicationContextException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.mapper.EmployeeMapper;
import ee.taltech.iti0302.repository.employee.Employee;
import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;
    private final SecretKey key;

    public EmployeeResponseDto getEmployee(Integer id) {
        Employee employee = employeeRepository.findById(id).get();
        
        return employeeMapper.mapToDto(employee);
    }

    public void deleteEmployee(Integer id) {
        Employee employee = employeeRepository.findById(id).get();
        employeeRepository.delete(employee);
    }

    public List<EmployeeResponseDto> getEmployees() {
        List<Employee> employees = employeeRepository.findAll();

        return employeeMapper.mapToDto(employees);
    }

    public void updateEmployee(Integer id, EmployeeResponseDto updates) {
        Employee employee = employeeRepository.findById(id).get();
        employee.setPassword(passwordEncoder.encode(updates.getPassword()));

        employeeMapper.updateEntityFromDto(updates, employee);
        employeeRepository.save(employee);
    }

    public EmployeeResponseDto getEmployeeByUsername(String username) {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + username));
        return employeeMapper.mapToDto(employee);
    }

    public boolean existsEmployeeByUsername(String username) {
        return employeeRepository.findByUsername(username).isPresent();
    }

    @Transactional
    public void createEmployee(CreateEmployeeRequest request) {
        Employee employee = employeeMapper.toEntity(request);
        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employeeRepository.save(employee);
    }

    public LoginResponse login(EmployeeLoginRequest request) {
        Employee employee = employeeRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Wrong username or password"));

        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            throw new ApplicationContextException("Wrong username or password");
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
}
