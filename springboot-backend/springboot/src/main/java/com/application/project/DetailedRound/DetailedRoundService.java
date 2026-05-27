package com.application.project.DetailedRound;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DetailedRoundService {

    private final DetailedRoundRepository repository;

    public DetailedRoundService(DetailedRoundRepository repository) {
        this.repository = repository;
    }

    
    @Transactional
    public DetailedRound save(DetailedRound detailedRound) {
        return repository.save(detailedRound); // DB will auto-generate ID
    }

    public List<DetailedRound> findAll() {
        return repository.findAll();
    }

    public DetailedRound findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Round not found"));
    }

    @Transactional
    public DetailedRound updateDetailedRound(Integer id, DetailedRound updatedRound) {

        DetailedRound existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Round not found"));

        existing.setRoundName(updatedRound.getRoundName());

        return repository.save(existing);
    }

    // ✅ DELETE
    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}