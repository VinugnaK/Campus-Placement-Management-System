package com.application.project.Auth;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final EmployeeRepository employeeRepository;

    public AuthController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body,
            HttpSession session
    ) {

        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest()
                    .body("Email and password required");
        }

        Employee employee = employeeRepository.findAll()
                .stream()
                .filter(e -> e.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        // BCrypt verification
        boolean matches = BCrypt.checkpw(password, employee.getPassword());

        if (!matches) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        session.setAttribute("EMPLOYEE_ID", employee.getId());

        String role = employee.getEmployeeStatus().getDesignation();

        return ResponseEntity.ok(Map.of(
                "id", employee.getId(),
                "name", employee.getName(),
                "email", employee.getEmail(),
                "role", role
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {

        Integer employeeId = (Integer) session.getAttribute("EMPLOYEE_ID");

        if (employeeId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Not logged in");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElse(null);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User not found");
        }

        String role = employee.getEmployeeStatus().getDesignation();

        return ResponseEntity.ok(Map.of(
                "id", employee.getId(),
                "name", employee.getName(),
                "email", employee.getEmail(),
                "role", role
        ));
    }
}