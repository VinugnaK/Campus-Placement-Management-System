package com.application.project.slot;

import java.time.LocalTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SlotRepository extends JpaRepository<Slot, Integer> {
	Optional<Slot> findByStartTimeAndEndTime(LocalTime startTime, LocalTime endTime);
	boolean existsByStartTimeAndEndTime(LocalTime startTime, LocalTime endTime);
	
	
	}
