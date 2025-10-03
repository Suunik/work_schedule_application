package ee.taltech.iti0302.service;

import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.EmployeeResponseDto;
import ee.taltech.iti0302.mapper.EmployeeMapper;
import ee.taltech.iti0302.repository.Employee;
import ee.taltech.iti0302.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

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

        return employees.stream()
        .map(employee -> employeeMapper.mapToDto(employee))
        .collect(Collectors.toList());
    }

    public boolean postEmployee(EmployeeResponseDto employee) {
        employeeRepository.save(employeeMapper.toEntity(employee));
        return true;
    }

    public EmployeeResponseDto updateEmployee(Integer id, Map<String, Object> updates) {
        Employee employee = employeeRepository.findById(id).get();

        updates.forEach((key, value) -> {
            switch (key) {
                case "name":
                    employee.setName((String) value);
                    break;
                case "organizationId":
                    employee.setOrganizationId((Integer) value);
                    break;
                case "username":
                    employee.setUsername((String) value);
                    break;
                case "password":
                    employee.setPassword((String) value);
                    break;
            }
        });
        Employee updatedEmployee = employeeRepository.save(employee);
        return employeeMapper.mapToDto(updatedEmployee);
    }
}
