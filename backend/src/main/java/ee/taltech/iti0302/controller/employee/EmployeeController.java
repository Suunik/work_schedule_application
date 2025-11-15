package ee.taltech.iti0302.controller.employee;

import ee.taltech.iti0302.config.LoginResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import ee.taltech.iti0302.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Slf4j
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping("/{id}")
    public EmployeeResponseDto getEmployee(@PathVariable("id") Integer id) {
        return employeeService.getEmployee(id);
    }

    @GetMapping()
    public List<EmployeeResponseDto> getEmployees() {
        return employeeService.getEmployees();
    }

    @PostMapping("/public")
    @ResponseStatus(HttpStatus.CREATED)
    public void createEmployee(@RequestBody CreateEmployeeRequest request) {
        log.info(" Name: " + request.getName() + "\n" +
                " Username: " + request.getUsername() + "\n" +
                " Password: " + request.getPassword());

        employeeService.createEmployee(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable("id") Integer id) {
        employeeService.deleteEmployee(id);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateEmployee(@PathVariable("id") Integer id,
                                                              @RequestBody EmployeeResponseDto employee) {
        employeeService.updateEmployee(id, employee);
    }

    @GetMapping("/me")
    public EmployeeResponseDto getCurrentEmployee(Authentication authentication) {
        String username = authentication.getName();
        return employeeService.getEmployeeByUsername(username);
    }

    @PostMapping("/public/login")
    public LoginResponse login(@RequestBody EmployeeLoginRequest request) {
        return employeeService.login(request);
    }
}
