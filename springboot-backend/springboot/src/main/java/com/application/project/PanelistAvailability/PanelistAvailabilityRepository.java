package com.application.project.PanelistAvailability;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.application.project.DriveDay.DriveDay;

import java.util.List;

@Repository
public interface PanelistAvailabilityRepository
        extends JpaRepository<PanelistAvailability, Integer> {

    List<PanelistAvailability> findByEmployee_Id(Integer employeeId);
    boolean existsByEmployee_IdAndDriveDay_Drive_Id(
            Integer employeeId,
            Integer driveId
    );

    void deleteByEmployee_IdAndDriveDay_Drive_Id(
            Integer employeeId,
            Integer driveId
    );

   
    long countByDriveDayAndEmployee_PannelistType(
            DriveDay driveDay,
            String pannelistType
    );
    long countByDriveDay_Drive_IdAndEmployee_PannelistType(
            Integer driveId,
            String pannelistType
    );

    List<PanelistAvailability>
    findByEmployee_IdAndDriveDay_Drive_Id(
            Integer employeeId,
            Integer driveId
    );
    long countByDriveDay_Drive_Id(Integer driveId);
    boolean existsByEmployee_IdAndDriveDay_Id(
            Integer employeeId,
            Integer driveDayId
    );
	boolean existsByEmployeeIdAndDriveDay(Integer employeeId, DriveDay day);
	
}