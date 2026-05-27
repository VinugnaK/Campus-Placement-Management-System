package com.application.project.PanelistDrive;


	import com.application.project.DriveDay.DriveDay;
	import org.springframework.data.jpa.repository.JpaRepository;
	import java.util.Optional;

	public interface PanelistDriveRepository extends JpaRepository<PanelistDrive, Integer> {

	    Optional<PanelistDrive> findByDriveDay(DriveDay driveDay);

	   
	}
