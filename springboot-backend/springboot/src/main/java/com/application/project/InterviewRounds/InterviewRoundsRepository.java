package com.application.project.InterviewRounds;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InterviewRoundsRepository
extends JpaRepository<InterviewRounds, Integer> {

long countByStudentDriveJob_Id(Integer studDriveJobId);

List<InterviewRounds> findByStudentDriveJob_Id(Integer studDriveJobId);

Optional<InterviewRounds>
findByStudentDriveJob_IdAndInterviewStatus_Status(
    Integer studentDriveJobId,
    String status
);

Optional<InterviewRounds>
findTopByStudentDriveJob_IdAndInterviewStatus_StatusOrderByIdDesc(
    Integer studentDriveJobId,
    String status
);

Optional<InterviewRounds>
findByStudentDriveJob_IdAndDetailedRound_Id(
    Integer studDriveJobId,
    Integer roundId
);
}