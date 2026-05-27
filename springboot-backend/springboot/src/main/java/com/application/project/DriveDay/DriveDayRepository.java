package com.application.project.DriveDay;
import java.util.List;

import com.application.project.Drive.Drive;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriveDayRepository extends JpaRepository<DriveDay, Integer> {
	 List<DriveDay> findByDrive(Drive drive);
	 
}
