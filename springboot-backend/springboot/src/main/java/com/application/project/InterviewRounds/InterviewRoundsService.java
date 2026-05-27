package com.application.project.InterviewRounds;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InterviewRoundsService {

    private final InterviewRoundsRepository repository;

    public InterviewRoundsService(InterviewRoundsRepository repository) {
        this.repository = repository;
    }

    // CREATE / UPDATE
    public InterviewRounds save(InterviewRounds interviewRounds) {
        return repository.save(interviewRounds);
    }

    // READ ALL
    public List<InterviewRounds> getAll() {
        return repository.findAll();
    }

    // READ BY ID
    public InterviewRounds getById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Interview round not found with id: " + id
                ));
    }

    // READ HISTORY BY STUDENTDRIVEJOB
    public List<InterviewRounds> getByStudentDriveJob(Integer studDriveJobId) {
        return repository.findByStudentDriveJob_Id(studDriveJobId);
    }

    // DELETE
    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
