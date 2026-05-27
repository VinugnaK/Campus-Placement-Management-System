package com.application.project.TierRound;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TierRoundRepository extends JpaRepository<TierRound, Integer> {

    // Existing method (keep this)
    
	boolean existsByDetailedRound_Id(Integer detailedRoundId);
	void deleteByDetailedRound_Id(Integer roundId);
	List<TierRound> findByTierTotalRound_IdOrderByRoundOrderAsc(Integer tierId);
	
    Optional<TierRound> findByTierTotalRound_IdAndRoundOrder(
            Integer tierTotalRoundId,
            Integer roundOrder
            
    );
}