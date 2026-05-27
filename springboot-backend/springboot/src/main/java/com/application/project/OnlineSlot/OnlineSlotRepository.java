package com.application.project.OnlineSlot;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.application.project.DriveDay.DriveDay;

public interface OnlineSlotRepository extends JpaRepository<OnlineSlot, Integer> {
	List<OnlineSlot> findByEmployee_Id(Integer employeeId);
	long countBySlotDriveDay_DriveDay_Drive_Id(Integer driveId);
	boolean existsByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(
	        Integer empId, Integer driveId);

	long countBySlotDriveDay_DriveDayAndEmployee_PannelistType(
	        DriveDay driveDay, String role);
	List<OnlineSlot> findBySlotDriveDay_Id(Integer slotDriveDayId);
	
	boolean existsByEmployee_IdAndSlotDriveDay_Id(
	        Integer employeeId,
	        Integer slotDriveDayId
	);

	long countBySlotDriveDay_Id(Integer slotDriveDayId);
	

    void deleteByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(
            Integer employeeId,
            Integer driveId
    );
    List<OnlineSlot> findByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(
            Integer employeeId, Integer driveId);


}
