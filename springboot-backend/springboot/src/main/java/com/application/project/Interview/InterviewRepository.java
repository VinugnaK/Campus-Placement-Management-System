package com.application.project.Interview;

import com.application.project.StudentDriveJob.StudentDriveJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InterviewRepository
        extends JpaRepository<Interview, Integer> {

    boolean existsByStudentDriveJob(StudentDriveJob studentDriveJob);

    Interview findByStudentDriveJob(StudentDriveJob studentDriveJob);

    Optional<Interview> findByStudentDriveJob_Id(Integer studentDriveJobId);
}