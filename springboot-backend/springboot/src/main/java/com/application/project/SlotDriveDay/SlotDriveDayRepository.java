package com.application.project.SlotDriveDay;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlotDriveDayRepository extends JpaRepository<SlotDriveDay, Integer> {

    List<SlotDriveDay> findByDriveDay_Drive_Id(Integer driveId);
    List<SlotDriveDay> findByDriveDay_Id(Integer driveDayId);
    boolean existsByDriveDay_IdAndSlot_Id(Integer driveDayId, Integer slotId);
}