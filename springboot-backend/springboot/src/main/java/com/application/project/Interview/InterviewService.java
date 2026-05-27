package com.application.project.Interview;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterviewService {

    private final InterviewRepository repository;

    public InterviewService(InterviewRepository repository) {
        this.repository = repository;
    }

    // CREATE / UPDATE
    public Interview save(Interview interview) {
        return repository.save(interview);
    }

    // READ ALL
    public List<Interview> getAll() {
        return repository.findAll();
    }

    // READ BY ID
    public Interview getById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interview not found with id: " + id));
    }

    // DELETE
    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
