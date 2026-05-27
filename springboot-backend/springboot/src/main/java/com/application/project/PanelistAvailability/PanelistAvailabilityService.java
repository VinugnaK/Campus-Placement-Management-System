package com.application.project.PanelistAvailability;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PanelistAvailabilityService {

    @Autowired
    private PanelistAvailabilityRepository repository;

    // CREATE / UPDATE
    public PanelistAvailability save(PanelistAvailability availability) {
        return repository.save(availability);
    }

    // READ ALL
    public List<PanelistAvailability> findAll() {
        return repository.findAll();
    }

    // READ BY ID
    public Optional<PanelistAvailability> findById(Integer id) {
        return repository.findById(id);
    }

    // DELETE
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}
