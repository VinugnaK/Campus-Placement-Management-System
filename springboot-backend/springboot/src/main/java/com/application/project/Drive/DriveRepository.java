package com.application.project.Drive;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DriveRepository extends JpaRepository<Drive, Integer> {
	List<Drive> findByDriveType_ModeContainingIgnoreCaseAndDriveStatus_StatusNameContainingIgnoreCase(
	        String mode,
	        String status
	);
}
