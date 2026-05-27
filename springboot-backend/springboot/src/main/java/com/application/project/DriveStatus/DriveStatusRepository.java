package com.application.project.DriveStatus;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DriveStatusRepository extends JpaRepository<DriveStatus, Integer> {
	Optional<DriveStatus> findByStatusNameIgnoreCase(String statusName);
}