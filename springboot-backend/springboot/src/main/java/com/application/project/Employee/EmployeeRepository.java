package com.application.project.Employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    /**
     * DASHBOARD FILTERS
     * JPA joins with the EmploymentStatus table to filter by status name (e.g., 'Active').
     */
    List<Employee> findByEmploymentStatusStatusName(String statusName);

    /**
     * VALIDATION
     * Used during Add/Update to prevent duplicate emails.
     */
    boolean existsByEmail(String email);

    /**
     * SEARCH
     * Case-insensitive name search filtered by active status.
     */
    List<Employee> findByNameContainingIgnoreCaseAndEmploymentStatusStatusName(String name, String statusName);

    // --- NATIVE QUERIES FOR EXPANDED VIEW STATS ---

    /**
     * DRIVE COUNT
     * Counts how many hiring drives this specific employee has created.
     */
    @Query(value = "SELECT COUNT(*) FROM drive WHERE employeeIdCreatedBy = :empId", nativeQuery = true)
    long countDrivesCreatedBy(@Param("empId") Integer empId);

    /**
     * INTERVIEW COUNT
     * Joins Employee with OnlineSlots and Interviews to count conducted sessions.
     */
    @Query(value = "SELECT COUNT(*) FROM interview i " +
                   "JOIN onlineslot os ON i.onlineSlotId = os.id " +
                   "WHERE os.employeeId = :empId", nativeQuery = true)
    long countInterviewsConductedBy(@Param("empId") Integer empId);

    // --- DELETE IMPACT CHECKS ---

    /**
     * Requirement: Check if deleting this employee will break other tables.
     * These help the "Delete Impact" logic.
     */
    @Query(value = "SELECT COUNT(*) FROM onlineslot WHERE employeeId = :empId", nativeQuery = true)
    long countLinkedSlots(@Param("empId") Integer empId);

    @Query(value = "SELECT COUNT(*) FROM panelistavailability WHERE employeeId = :empId", nativeQuery = true)
    long countLinkedAvailability(@Param("empId") Integer empId);
}