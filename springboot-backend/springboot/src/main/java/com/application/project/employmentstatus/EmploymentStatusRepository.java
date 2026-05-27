package com.application.project.employmentstatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmploymentStatusRepository 
        extends JpaRepository<EmploymentStatus, Integer> {

    Optional<EmploymentStatus> findByStatusNameIgnoreCase(String statusName);
}