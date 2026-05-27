package com.application.project.employmentstatus;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employment-status")
public class EmploymentStatusController {

    private final EmploymentStatusService service;

    public EmploymentStatusController(EmploymentStatusService service) {
        this.service = service;
    }

    @GetMapping
    public List<EmploymentStatus> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public EmploymentStatus getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    public EmploymentStatus create(@RequestBody Map<String,String> body) {
        return service.create(body.get("statusName"));
    }

    @PutMapping("/{id}")
    public EmploymentStatus update(
            @PathVariable Integer id,
            @RequestBody Map<String,String> body) {
        return service.update(id, body.get("statusName"));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}