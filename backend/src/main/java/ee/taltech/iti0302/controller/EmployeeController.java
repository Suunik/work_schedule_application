package ee.taltech.iti0302.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ee.taltech.iti0302.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Slf4j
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

    @GetMapping("/getEmployees")
    public List<EmployeeResponseDto> getEmployees() {
        return employeeService.getEmployees();
    }

    @PostMapping("/postEmployee")
    public boolean postEmployee(@RequestBody EmployeeResponseDto request) {
        log.info("ID: " + request.getId() + "\n" +
        " Name: " + request.getName() + "\n" +
        " OrganizationID: " + request.getOrganizationId() + "\n" +
        " Username: " + request.getUsername() + "\n" +
        " Password: " + request.getPassword());

        return employeeService.postEmployee(request);
    }

    @DeleteMapping("/deleteEmployee/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable("id") Integer id) {
        employeeService.deleteEmployee(id);
    }

    @PatchMapping("/updateEmployee/{id}")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(@PathVariable("id") Integer id,
                                                              @RequestBody EmployeeResponseDto employee) {
        EmployeeResponseDto updatedEmployee = employeeService.updateEmployee(id, employee);
        return ResponseEntity.ok(updatedEmployee);
    }
}
