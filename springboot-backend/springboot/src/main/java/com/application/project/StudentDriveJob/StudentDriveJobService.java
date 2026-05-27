package com.application.project.StudentDriveJob;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentDriveJobService {

    private final StudentDriveJobRepository repository;

    public StudentDriveJobService(StudentDriveJobRepository repository) {
        this.repository = repository;
    }

    public StudentDriveJob create(StudentDriveJob studentDriveJob) {
        return repository.save(studentDriveJob);
    }

    public List<StudentDriveJob> getAll() {
        return repository.findAll();
    }

    public StudentDriveJob getById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "StudentDriveJob not found with id: " + id));
    }

    public StudentDriveJob update(Integer id, StudentDriveJob updated) {
        StudentDriveJob existing = getById(id);

        existing.setDriveJob(updated.getDriveJob());
        existing.setStudent(updated.getStudent());

        return repository.save(existing);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
