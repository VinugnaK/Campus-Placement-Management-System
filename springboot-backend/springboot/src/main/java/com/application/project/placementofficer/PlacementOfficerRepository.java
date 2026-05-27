package com.application.project.placementofficer;

import com.application.project.college.College;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlacementOfficerRepository extends JpaRepository<PlacementOfficer, Integer> {

    /**
     * Finds officers using the College Entity object.
     */
    List<PlacementOfficer> findByCollege(College college);

    /**
     * Finds officers using just the College ID.
     * This is the "Correct" way for your Service layer to work because 
     * it avoids unnecessary database joins.
     */
    List<PlacementOfficer> findByCollegeId(Integer collegeId);
}