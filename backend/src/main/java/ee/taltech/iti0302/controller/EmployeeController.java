package ee.taltech.iti0302.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ee.taltech.iti0302.service.EmployeeService;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    
    @GetMapping("/hello")
    public String helloWorld() {
        return "Hello world";
    }

    @GetMapping("/getEmployee/{id}")
    public EmployeeResponseDto getEmployee(@PathVariable("id") Integer id) {
        return employeeService.getEmployee(id);
    }

    @DeleteMapping("/deleteEmployee/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable("id") Integer id) {
        employeeService.deleteEmployee(id);
    }

    @PatchMapping("/updateEmployee/{id}")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(@PathVariable("id") Integer id,
                                                              @RequestBody Map<String, Object> updates) {
        EmployeeResponseDto updatedEmployee = employeeService.updateEmployee(id, updates);
        return ResponseEntity.ok(updatedEmployee);
    }
}
