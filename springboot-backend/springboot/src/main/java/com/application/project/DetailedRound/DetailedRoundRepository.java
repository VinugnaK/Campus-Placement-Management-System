package com.application.project.DetailedRound;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DetailedRoundRepository extends JpaRepository<DetailedRound, Integer> {
    
	boolean existsByRoundNameIgnoreCase(String roundName);
	boolean existsByRoundNameIgnoreCaseAndIdNot(String roundName, Integer id);
    
}