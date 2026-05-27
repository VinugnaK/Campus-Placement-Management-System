package com.application.project.status;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatusService {

    private final StatusRepository statusRepository;

    public StatusService(StatusRepository statusRepository) {
        this.statusRepository = statusRepository;
    }

    // Create
    public Status createStatus(Status status) {
        if (statusRepository.existsByStatusName(status.getStatusName())) {
            throw new RuntimeException("Status already exists");
        }
        return statusRepository.save(status);
    }

    // Read All
    public List<Status> getAllStatuses() {
        return statusRepository.findAll();
    }

    // Read by ID
    public Status getStatusById(Integer id) {
        return statusRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Status not found with id: " + id));
    }

    // Update
    public Status updateStatus(Integer id, Status updatedStatus) {
        Status existing = getStatusById(id);
        existing.setStatusName(updatedStatus.getStatusName());
        return statusRepository.save(existing);
    }

    // Delete
    public void deleteStatus(Integer id) {
        if (!statusRepository.existsById(id)) {
            throw new RuntimeException("Status not found with id: " + id);
        }
        statusRepository.deleteById(id);
    }
}