package com.application.project.Job;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.validation.constraints.NotNull;

@Repository
public interface JobRepository extends JpaRepository<Job, Integer> {

    // Keep this exactly as it is for your friends
    Optional<Job> findByJobRoleIgnoreCase(@NotNull String jobName);

    // ADDED: New method for your Recruiter Flow duplicate check
    Optional<Job> findByJobRoleIgnoreCaseAndTierId(String jobRole, Integer tierId);

}