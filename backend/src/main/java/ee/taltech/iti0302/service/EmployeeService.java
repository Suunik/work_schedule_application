package ee.taltech.iti0302.service;

import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.mapper.EmployeeMapper;
import ee.taltech.iti0302.repository.employee.Employee;
import ee.taltech.iti0302.repository.employee.EmployeeRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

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

        return employeeMapper.mapToDto(employees);
    }

    public void updateEmployee(Integer id, EmployeeResponseDto updates) {
        Employee employee = employeeRepository.findById(id).get();

        employeeMapper.updateEntityFromDto(updates, employee);
        employeeRepository.save(employee);
    }

    public boolean postEmployee(EmployeeResponseDto employee) {
        employeeRepository.save(employeeMapper.toEntity(employee));
        return true;
    }
}
