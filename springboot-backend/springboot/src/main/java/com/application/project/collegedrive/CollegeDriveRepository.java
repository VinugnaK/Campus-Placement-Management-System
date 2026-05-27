package com.application.project.collegedrive;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.Optional;
public interface CollegeDriveRepository extends JpaRepository<CollegeDrive, Integer> {

    List<CollegeDrive> findByDrive_Id(Integer driveId);

    List<CollegeDrive> findByCollege_Id(Integer collegeId);
    
    boolean existsByCollege_Id(Integer collegeId);
    
    
    List<CollegeDrive> findByCollege_NameStartingWithIgnoreCase(String name);
    

}