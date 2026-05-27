package com.application.project.employmentstatus;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmploymentStatusService {

    private final EmploymentStatusRepository repository;

    public EmploymentStatusService(EmploymentStatusRepository repository) {
        this.repository = repository;
    }

    public List<EmploymentStatus> getAll() {
        return repository.findAll();
    }

    public EmploymentStatus getById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Status not found"));
    }

    public EmploymentStatus create(String statusName) {
        repository.findByStatusNameIgnoreCase(statusName)
                .ifPresent(s -> {
                    throw new RuntimeException("Status already exists");
                });

        EmploymentStatus status = new EmploymentStatus();
        status.setStatusName(statusName);
        return repository.save(status);
    }

    public EmploymentStatus update(Integer id, String statusName) {
        EmploymentStatus status = getById(id);
        status.setStatusName(statusName);
        return repository.save(status);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}