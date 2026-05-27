package com.application.project.Employee;

import com.application.project.employmentstatus.EmploymentStatus;
import com.application.project.EmployeeStatus.EmployeeStatus;
import com.application.project.model.GetEmployeeCounts200Response;
import com.application.project.context.EmployeeContext;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.security.SecureRandom;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class EmployeeService {

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern STRONG_PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])\\S{8,}$");

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmailService emailService;

    @PersistenceContext
    private EntityManager entityManager;

    public record EmployeeCreationResult(Employee employee, String temporaryPassword) {}
    private String generatePassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    private Employee getLoggedInRecruiter() {
        Integer currentId = EmployeeContext.get();
        if (currentId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");

        Employee emp = employeeRepository.findById(currentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee record not found"));

        if (emp.getEmployeeStatus() == null || emp.getEmployeeStatus().getId() != 2)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Only recruiters can manage employees");

        return emp;
    }

    public long getInterviewCount(Integer id) {
        return employeeRepository.countInterviewsConductedBy(id);
    }

    public long getDriveCount(Integer id) {
        return employeeRepository.countDrivesCreatedBy(id);
    }

    public List<Employee> getAllActiveEmployees() {
        getLoggedInRecruiter();
        return employeeRepository.findByEmploymentStatusStatusName("Active");
    }

    public Employee getEmployeeById(Integer id) {
        getLoggedInRecruiter();
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    public GetEmployeeCounts200Response calculateCounts() {
        getLoggedInRecruiter();

        List<Employee> activeEmployees = employeeRepository.findByEmploymentStatusStatusName("Active");
        GetEmployeeCounts200Response counts = new GetEmployeeCounts200Response();
        counts.setAll(activeEmployees.size());

        counts.setRecruiter((int) activeEmployees.stream()
                .filter(e -> e.getEmployeeStatus() != null &&
                        "Recruiter".equalsIgnoreCase(e.getEmployeeStatus().getDesignation()))
                .count());

        counts.setPannelist((int) activeEmployees.stream()
                .filter(e -> e.getEmployeeStatus() != null &&
                        "Pannelist".equalsIgnoreCase(e.getEmployeeStatus().getDesignation()))
                .count());

        counts.setViewer((int) activeEmployees.stream()
                .filter(e -> e.getEmployeeStatus() != null &&
                        "Viewer".equalsIgnoreCase(e.getEmployeeStatus().getDesignation()))
                .count());

        return counts;
    }

    @Transactional
    public void deactivateEmployee(Integer id) {
        getLoggedInRecruiter();

        if (id.equals(EmployeeContext.get())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Security Error: You cannot deactivate yourself");
        }

        employeeRepository.findById(id).ifPresentOrElse(employee -> {
            employee.setEmploymentStatus(entityManager.getReference(EmploymentStatus.class, 2));
            employeeRepository.save(employee);
        }, () -> {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee ID not found");
        });
    }

    @Transactional
    public EmployeeCreationResult addEmployee(Employee employee, Integer employeeStatusId) {
        getLoggedInRecruiter();

        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
        }

        String rawPassword = generatePassword(10);
        employee.setPassword(BCrypt.hashpw(rawPassword, BCrypt.gensalt()));
        employee.setEmploymentStatus(entityManager.getReference(EmploymentStatus.class, 1));

        if (employeeStatusId != null) {
            employee.setEmployeeStatus(entityManager.getReference(EmployeeStatus.class, employeeStatusId));
        }

        Employee savedEmployee = employeeRepository.save(employee);
        emailService.sendEmployeeCredentials(
                savedEmployee.getEmail(),
                savedEmployee.getName(),
                rawPassword
        );
        return new EmployeeCreationResult(savedEmployee, rawPassword);
    }

    @Transactional
    public Employee updateEmployee(Integer id, Employee updatedData) {
        getLoggedInRecruiter();

        return employeeRepository.findById(id).map(existing -> {
            existing.setName(updatedData.getName());
            existing.setPhoneNumber(updatedData.getPhoneNumber());
            existing.setEmail(updatedData.getEmail());
            existing.setGender(updatedData.getGender());
            existing.setBu(updatedData.getBu());
            existing.setLevel(updatedData.getLevel());
            existing.setPannelistType(updatedData.getPannelistType());

            if (updatedData.getPassword() != null && !updatedData.getPassword().isEmpty()) {
                existing.setPassword(BCrypt.hashpw(updatedData.getPassword(), BCrypt.gensalt()));
            }

            if (updatedData.getEmployeeStatus() != null && updatedData.getEmployeeStatus().getId() != null) {
                Integer newStatusId = updatedData.getEmployeeStatus().getId();
                if (id.equals(EmployeeContext.get()) && newStatusId != 2) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Security Error: You cannot demote yourself.");
                }
                existing.setEmployeeStatus(entityManager.getReference(EmployeeStatus.class, newStatusId));
            }

            return employeeRepository.save(existing);
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    @Transactional
    public void changeOwnPassword(String oldPassword, String newPassword) {
        Integer currentId = EmployeeContext.get();
        if (currentId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");
        }

        Employee employee = employeeRepository.findById(currentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee record not found"));

        if (oldPassword == null || oldPassword.isBlank() || newPassword == null || newPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Old password and new password are required");
        }

        if (!BCrypt.checkpw(oldPassword, employee.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Old password is incorrect");
        }

        validatePasswordStrength(newPassword);
        employee.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        employeeRepository.save(employee);
    }

    private void validatePasswordStrength(String password) {
        if (password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password is required");
        }

        if (!STRONG_PASSWORD_PATTERN.matcher(password).matches()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must be at least 8 characters and include uppercase, lowercase, number, special character, and no spaces"
            );
        }
    }
}
