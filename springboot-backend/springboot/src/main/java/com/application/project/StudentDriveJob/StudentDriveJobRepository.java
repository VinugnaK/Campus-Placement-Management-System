package com.application.project.StudentDriveJob;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudentDriveJobRepository extends JpaRepository<StudentDriveJob, Integer> {

    List<StudentDriveJob> findByStudent_Id(Integer studentId);
    List<StudentDriveJob> findByDriveJob_Drive_Id(Integer driveId);

}
