package com.application.project.college;

import com.application.project.api.CollegesApi;
import com.application.project.model.College;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
public class CollegeController implements CollegesApi {

    @Autowired
    private CollegeService collegeService;

    // 1. GET /colleges/tier/{tierId}
    @Override
    public ResponseEntity<List<College>> getByTier(@PathVariable("tierId") Integer tierId) {
        // Service handles filtering by tierId AND statusId = 1
        return ResponseEntity.ok(collegeService.getCollegesByTierId(tierId));
    }

    // 2. GET /colleges/{id}
    @Override
    public ResponseEntity<College> getCollegeProfile(@PathVariable("id") Integer id) {
        College profile = collegeService.getCollegeProfile(id);
        return profile != null ? ResponseEntity.ok(profile) : ResponseEntity.notFound().build();
    }

    // 3. DELETE /colleges/{id}
    @Override
    public ResponseEntity<Void> offboardCollege(@PathVariable("id") Integer id) {
        /** * Logic: This calls the service which performs a 'Soft Delete' 
         * by updating the status_id to 2 (Inactive) instead of a physical deletion.
         */
        collegeService.offboardCollege(id);
        return ResponseEntity.noContent().build();
    }

    // 4. POST /colleges
    @Override
    public ResponseEntity<College> onboardCollege(@Valid @RequestBody College college) {
        // Service sets statusId = 1 during the save process
        return ResponseEntity.ok(collegeService.onboardCollege(college));
    }

    // 5. GET /colleges
    @Override
    public ResponseEntity<List<College>> searchColleges(
            @Valid @RequestParam(value = "name", required = false) String name,
            @Valid @RequestParam(value = "location", required = false) String location,
            @Valid @RequestParam(value = "tier", required = false) Integer tier) {
        /**
         * Logic: We pass the filters to the service. 
         * The service ensures only Active colleges (statusId = 1) are returned.
         */
        return ResponseEntity.ok(collegeService.searchColleges(name));
    }

    // 6. PUT /colleges/{id}
    @Override
    public ResponseEntity<College> updateCollegeDetails(
            @PathVariable("id") Integer id, 
            @Valid @RequestBody College college) {
        College updated = collegeService.updateCollege(id, college);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
}