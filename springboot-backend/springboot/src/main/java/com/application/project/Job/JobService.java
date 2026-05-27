package com.application.project.Job;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.tier.Tier;
import com.application.project.context.EmployeeContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobService {

    @Autowired
    private JobRepository repository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // ================= AUTHENTICATION HELPER =================
    
    private Employee getLoggedInRecruiter() {
        Integer employeeId = EmployeeContext.get();
        
        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (emp.getEmployeeStatus() == null || emp.getEmployeeStatus().getId() != 2)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters can access Job Management");

        return emp;
    }

    // ================= SERVICE METHODS =================

    /**
     * Operation: getAllJobs (DASHBOARD)
     * CHANGE: Added security check to block unauthorized access to the list
     */
    public List<com.application.project.model.Job> getAllJobs(String search, Integer tierId) {
        getLoggedInRecruiter(); // Locks the job dashboard

        return repository.findAll().stream()
            .filter(e -> (search == null || search.isEmpty() || e.getJobRole().toLowerCase().contains(search.toLowerCase())))
            .filter(e -> (tierId == null || (e.getTier() != null && e.getTier().getId().equals(tierId))))
            .map(this::mapToModel)
            .collect(Collectors.toList());
    }

    /**
     * Operation: getJobById
     * CHANGE: Added security check
     */
    public com.application.project.model.Job getJobById(Integer id) {
        getLoggedInRecruiter(); // Blocks unauthorized viewing of specific jobs

        Job entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found with id: " + id));
        return mapToModel(entity);
    }

    @Transactional
    public com.application.project.model.Job createJob(com.application.project.model.Job jobModel) {
        Employee recruiter = getLoggedInRecruiter();

        repository.findByJobRoleIgnoreCaseAndTierId(jobModel.getJobRole(), jobModel.getTier())
            .ifPresent(existing -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, 
                    "Job '" + jobModel.getJobRole() + "' already exists in this Tier.");
            });

        Job entity = new Job();
        entity.setJobRole(jobModel.getJobRole().trim());
        
        if (jobModel.getTier() != null) {
            Tier t = new Tier();
            t.setId(jobModel.getTier());
            entity.setTier(t);
        }

        entity.setEmployee(recruiter); 
        return mapToModel(repository.save(entity));
    }

    @Transactional
    public com.application.project.model.Job updateJob(Integer id, com.application.project.model.Job jobModel) {
        getLoggedInRecruiter(); 
        
        Job existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));

        repository.findByJobRoleIgnoreCaseAndTierId(jobModel.getJobRole(), jobModel.getTier())
            .ifPresent(duplicate -> {
                if (!duplicate.getId().equals(id)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Another job with this name already exists in this Tier.");
                }
            });
        
        existing.setJobRole(jobModel.getJobRole().trim());
        if (jobModel.getTier() != null) {
            Tier t = new Tier();
            t.setId(jobModel.getTier());
            existing.setTier(t);
        }
        
        return mapToModel(repository.save(existing));
    }

    @Transactional
    public void deleteJob(Integer id) {
        getLoggedInRecruiter(); 
        
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot delete: Job not found");
        }
        
        repository.deleteById(id);
    }

    // --- MAPPING LOGIC ---

    private com.application.project.model.Job mapToModel(Job entity) {
        com.application.project.model.Job model = new com.application.project.model.Job();
        model.setId(entity.getId());
        model.setJobRole(entity.getJobRole());
        
        if (entity.getEmployee() != null) {
            model.setEmployeeId(entity.getEmployee().getId());
        }
        if (entity.getTier() != null) {
            model.setTier(entity.getTier().getId());
        }
        return model;
    }
}