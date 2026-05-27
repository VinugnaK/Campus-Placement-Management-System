package com.application.project.college;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.placementofficer.PlacementOfficer;
import com.application.project.placementofficer.PlacementOfficerService;
import com.application.project.tier.Tier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CollegeService {

    @Autowired private CollegeRepository collegeRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private PlacementOfficerService officerService;

    // ================= AUTHENTICATION HELPER =================
    
    /**
     * Ensures only a logged-in Recruiter (Designation ID 2) can access.
     */
    private Employee getLoggedInRecruiter() {
        Integer employeeId = EmployeeContext.get();
        
        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        // Recruiter check based on your designation table (ID 2 = Recruiter)
        if (emp.getEmployeeStatus() == null || emp.getEmployeeStatus().getId() != 2)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters can access College Management");

        return emp;
    }

    // ================= SERVICE METHODS =================

    /**
     * 1. SEARCH & GET ALL (Dashboard)
     */
    public List<com.application.project.model.College> searchColleges(String name) {
        getLoggedInRecruiter(); // Security Check

        List<College> entities;
        if (name == null || name.trim().isEmpty()) {
            entities = collegeRepository.findByStatusId(1);
        } else {
            entities = collegeRepository.findByNameContainingIgnoreCaseAndStatusId(name, 1);
        }

        return entities.stream()
            .map(e -> mapToModel(e, null)) 
            .collect(Collectors.toList());
    }

    /**
     * 2. GET BY TIER: Only return Active
     */
    public List<com.application.project.model.College> getCollegesByTierId(Integer tierId) {
        getLoggedInRecruiter(); // Security Check

        return collegeRepository.findByTierIdAndStatusId(tierId, 1).stream()
                .map(e -> mapToModel(e, null))
                .collect(Collectors.toList());
    }

    /**
     * 3. GET BY ID: Fetch profile + Placement Officer
     */
    public com.application.project.model.College getCollegeProfile(Integer id) {
        getLoggedInRecruiter(); // Security Check

        College college = collegeRepository.findById(id).orElse(null);
        
        if (college == null || (college.getStatusId() != null && college.getStatusId() == 2)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "College not found or inactive");
        }
        
        List<PlacementOfficer> officers = officerService.getPlacementOfficersByCollegeId(id);
        PlacementOfficer officer = (officers != null && !officers.isEmpty()) ? officers.get(0) : null;
        
        return mapToModel(college, officer);
    }

    /**
     * 4. CREATE (Onboard): Set default Status to 1 (Active)
     */
    @Transactional
    public com.application.project.model.College onboardCollege(com.application.project.model.College model) {
        getLoggedInRecruiter(); // Security Check

        College entity = mapToEntity(model);
        entity.setStatusId(1); 
        College saved = collegeRepository.save(entity);
        return mapToModel(saved, null);
    }

    /**
     * 5. UPDATE
     */
    @Transactional
    public com.application.project.model.College updateCollege(Integer id, com.application.project.model.College model) {
        getLoggedInRecruiter(); // Security Check

        return collegeRepository.findById(id).map(existing -> {
            existing.setName(model.getName());
            existing.setLocation(model.getLocation());
            if (model.getTier() != null) {
                Tier t = new Tier(); 
                t.setId(model.getTier());
                existing.setTier(t);
            }
            return mapToModel(collegeRepository.save(existing), null);
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "College not found"));
    }

    /**
     * 6. THE SOFT DELETE: Updates statusId to 2
     */
    @Transactional
    public void offboardCollege(Integer id) {
        getLoggedInRecruiter(); // Security Check

        collegeRepository.findById(id).ifPresentOrElse(college -> {
            college.setStatusId(2); // 2 = Inactive/Deleted
            collegeRepository.save(college);
        }, () -> {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "College not found");
        });
    }

    // --- MAPPING LOGIC (Preserved Exactly) ---

    private com.application.project.model.College mapToModel(College entity, PlacementOfficer officer) {
        com.application.project.model.College model = new com.application.project.model.College();
        model.setId(entity.getId());
        model.setName(entity.getName());
        model.setLocation(entity.getLocation());
        if (entity.getTier() != null) model.setTier(entity.getTier().getId());
        
        if (officer != null) {
            com.application.project.model.PlacementOfficer oModel = new com.application.project.model.PlacementOfficer();
            oModel.setId(officer.getId());
            oModel.setName(officer.getName());
            oModel.setEmail(officer.getEmail());
            oModel.setPhoneNumber(officer.getPhoneNumber());
            model.setPlacementOfficer(oModel);
        }
        return model;
    }

    private College mapToEntity(com.application.project.model.College model) {
        College entity = new College();
        entity.setName(model.getName());
        entity.setLocation(model.getLocation());
        if (model.getTier() != null) {
            Tier t = new Tier(); 
            t.setId(model.getTier());
            entity.setTier(t);
        }
        return entity;
    }
}