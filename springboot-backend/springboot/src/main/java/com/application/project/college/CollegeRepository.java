package com.application.project.college;

import com.application.project.tier.Tier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CollegeRepository extends JpaRepository<College, Integer> {

    /**
     * 1. Original Method: Finds colleges by the Tier object.
     */
    List<College> findByTier(Tier tier);

    /**
     * 2. Original Method: Finds colleges directly by the Tier ID.
     */
    List<College> findByTierId(Integer tierId);

    /**
     * 3. Original Method: Finds colleges by name containing a string (Case Insensitive).
     */
    List<College> findByNameContainingIgnoreCase(String name);

    // --- EXTRA LOGIC FOR SOFT DELETE (Status Filtering) ---

    /**
     * 4. Finds ONLY Active colleges by Tier ID.
     * Use this in your Service to hide "deleted" colleges.
     */
    List<College> findByTierIdAndStatusId(Integer tierId, Integer statusId);

    /**
     * 5. Finds ONLY Active colleges by name.
     */
    List<College> findByNameContainingIgnoreCaseAndStatusId(String name, Integer statusId);

    /**
     * 6. General find by status.
     */
    List<College> findByStatusId(Integer statusId);
}