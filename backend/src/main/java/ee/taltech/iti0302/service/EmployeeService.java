package ee.taltech.iti0302.service;

import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.EmployeeResponseDto;
import ee.taltech.iti0302.mapper.EmployeeMapper;
import ee.taltech.iti0302.repository.Employee;
import ee.taltech.iti0302.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;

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
}
