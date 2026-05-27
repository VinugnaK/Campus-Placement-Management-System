package com.application.project.Employee;

import com.application.project.api.EmployeesApi;
import com.application.project.model.Employee;
import com.application.project.model.DashboardResponse;
import com.application.project.model.ChangePasswordRequest;
import com.application.project.model.ChangePasswordResponse;
import com.application.project.model.GetEmployeeCounts200Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.openapitools.jackson.nullable.JsonNullable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.*;
import java.util.stream.Collectors;

@RestController
public class EmployeeController implements EmployeesApi {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private HttpServletRequest request;

    private boolean isNotAuthenticated() {
        HttpSession session = request.getSession(false);
        return session == null || session.getAttribute("EMPLOYEE_ID") == null;
    }

    @Override
    public ResponseEntity getEmployeeById(Integer id) {
        if (isNotAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        com.application.project.Employee.Employee entity = employeeService.getEmployeeById(id);
        if (entity == null) return ResponseEntity.notFound().build();

        String tab = request.getParameter("tab");
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", entity.getId());
        response.put("name", entity.getName());
        response.put("bu", entity.getBu());
        response.put("level", entity.getLevel());
        response.put("designation", entity.getEmployeeStatus() != null
                ? entity.getEmployeeStatus().getDesignation() : "N/A");

        response.put("interviewCount", employeeService.getInterviewCount(id));
        response.put("driveCount", employeeService.getDriveCount(id));

        if ("overview".equalsIgnoreCase(tab)) {
            Map<String, Object> overview = new HashMap<>();
            overview.put("email", entity.getEmail());
            overview.put("phoneNumber", entity.getPhoneNumber());
            overview.put("gender", entity.getGender());
            response.put("overviewTab", overview);
        } else if ("activity".equalsIgnoreCase(tab)) {
            response.put("activityTab", new ArrayList<>());
        }

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<DashboardResponse> getAllEmployees(String search, String sortBy) {
        if (isNotAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        List<com.application.project.Employee.Employee> activeEntities = employeeService.getAllActiveEmployees();

        if (search != null && !search.isEmpty()) {
            activeEntities = activeEntities.stream()
                    .filter(e -> e.getName().toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        }

        DashboardResponse response = new DashboardResponse();
        response.setEmployees(activeEntities.stream()
                .map(this::mapToSummaryDto)
                .collect(Collectors.toList()));

        response.setCounts(employeeService.calculateCounts());
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Employee> addEmployee(Employee dto) {
        if (isNotAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        com.application.project.Employee.Employee entity = new com.application.project.Employee.Employee();
        updateEntityFromDto(entity, dto);

        EmployeeService.EmployeeCreationResult created =
                employeeService.addEmployee(entity, dto.getEmployeeStatusId());

        return ResponseEntity.ok(mapToFullDto(created.employee()));
    }

    @Override
    public ResponseEntity<Employee> updateEmployee(Integer id, Employee dto) {
        if (isNotAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        com.application.project.Employee.Employee updateData = new com.application.project.Employee.Employee();
        updateEntityFromDto(updateData, dto);

        if (dto.getEmployeeStatusId() != null) {
            com.application.project.EmployeeStatus.EmployeeStatus statusObj =
                    new com.application.project.EmployeeStatus.EmployeeStatus();
            statusObj.setId(dto.getEmployeeStatusId());
            updateData.setEmployeeStatus(statusObj);
        }

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            updateData.setPassword(dto.getPassword());
        }

        com.application.project.Employee.Employee result = employeeService.updateEmployee(id, updateData);
        return ResponseEntity.ok(mapToFullDto(result));
    }

    @Override
    public ResponseEntity<Void> deleteEmployee(Integer id) {
        if (isNotAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        employeeService.deactivateEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ChangePasswordResponse> changeOwnPassword(ChangePasswordRequest body) {
        if (isNotAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        employeeService.changeOwnPassword(body.getOldPassword(), body.getNewPassword());

        ChangePasswordResponse response = new ChangePasswordResponse();
        response.setMessage("Password updated successfully");
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<GetEmployeeCounts200Response> getEmployeeCounts() {
        if (isNotAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        return ResponseEntity.ok(employeeService.calculateCounts());
    }

    private void updateEntityFromDto(com.application.project.Employee.Employee e, Employee d) {
        e.setName(d.getName());
        e.setEmail(d.getEmail());
        e.setPhoneNumber(d.getPhoneNumber());
        e.setGender(d.getGender());
        e.setBu(d.getBu());
        e.setLevel(d.getLevel());

        if (d.getPannelistType() != null) {
            e.setPannelistType(d.getPannelistType().orElse(null));
        }
    }

    private Employee mapToSummaryDto(com.application.project.Employee.Employee e) {
        Employee d = new Employee();
        d.setId(e.getId());
        d.setName(e.getName());
        d.setBu(e.getBu());
        d.setLevel(e.getLevel());
        if (e.getEmployeeStatus() != null) d.setEmployeeStatusId(e.getEmployeeStatus().getId());
        return d;
    }

    private Employee mapToFullDto(com.application.project.Employee.Employee e) {
        Employee d = mapToSummaryDto(e);
        d.setEmail(e.getEmail());
        d.setPhoneNumber(e.getPhoneNumber());
        d.setGender(e.getGender());
        d.setPannelistType(JsonNullable.of(e.getPannelistType()));
        return d;
    }
}
