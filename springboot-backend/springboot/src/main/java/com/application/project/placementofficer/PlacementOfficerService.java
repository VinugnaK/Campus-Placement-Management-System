package com.application.project.placementofficer;

import com.application.project.college.College;
import com.application.project.college.CollegeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PlacementOfficerService {

    @Autowired
    private PlacementOfficerRepository poRepository;

    @Autowired
    private CollegeRepository collegeRepository;

    /**
     * Fetch all officers for the general list view.
     */
    public List<PlacementOfficer> getAllPlacementOfficers() {
        return poRepository.findAll();
    }

    /**
     * Find a specific officer by ID.
     */
    public PlacementOfficer getPlacementOfficerById(Integer id) {
        return poRepository.findById(id).orElse(null);
    }

    /**
     * Logic for 'getOfficersByInstitution'.
     * Directly finds officers linked to a specific college.
     */
    public List<PlacementOfficer> getPlacementOfficersByCollegeId(Integer collegeId) {
        return poRepository.findByCollegeId(collegeId);
    }

    /**
     * Logic for 'assignPlacementOfficer'.
     * We lookup the college here to ensure the relationship is mapped correctly.
     */
    @Transactional
    public PlacementOfficer createPlacementOfficer(PlacementOfficer officer, Integer collegeId) {
        if (collegeId != null) {
            collegeRepository.findById(collegeId).ifPresent(officer::setCollege);
        }
        return poRepository.save(officer);
    }

    /**
     * Updates an existing officer. 
     * Uses @Transactional to ensure the update is atomic.
     */
    @Transactional
    public PlacementOfficer updatePlacementOfficer(Integer id, PlacementOfficer updatedData, Integer collegeId) {
        return poRepository.findById(id)
                .map(existing -> {
                    existing.setName(updatedData.getName());
                    existing.setPhoneNumber(updatedData.getPhoneNumber());
                    existing.setEmail(updatedData.getEmail());
                    
                    // Update college link if a new collegeId is provided
                    if (collegeId != null) {
                        collegeRepository.findById(collegeId).ifPresent(existing::setCollege);
                    }
                    
                    return poRepository.save(existing);
                })
                .orElse(null);
    }

    /**
     * Fixed Table Logic:
     * We only attempt to delete the officer record. 
     * If the DB blocks it (due to links in other tables), an exception is thrown.
     */
    @Transactional
    public void deletePlacementOfficer(Integer id) {
        poRepository.deleteById(id);
    }
}