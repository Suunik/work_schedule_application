package ee.taltech.iti0302.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ee.taltech.iti0302.service.EmployeeService;
import lombok.RequiredArgsConstructor;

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
}
