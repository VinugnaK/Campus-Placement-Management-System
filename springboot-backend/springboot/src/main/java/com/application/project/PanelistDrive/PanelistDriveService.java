package com.application.project.PanelistDrive;

import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PanelistDriveService {

    private final PanelistDriveRepository panelistDriveRepository;
    private final DriveDayRepository driveDayRepository;

    public PanelistDriveService(PanelistDriveRepository panelistDriveRepository,
                                DriveDayRepository driveDayRepository) {
        this.panelistDriveRepository = panelistDriveRepository;
        this.driveDayRepository = driveDayRepository;
    }

   
    public PanelistDrive create(PanelistDrive panelistDrive) {

        Integer driveDayId = panelistDrive.getDriveDay().getId();

        DriveDay driveDay = driveDayRepository.findById(driveDayId)
                .orElseThrow(() ->
                        new RuntimeException("DriveDay not found with id: " + driveDayId));

        panelistDrive.setDriveDay(driveDay);

        return panelistDriveRepository.save(panelistDrive);
    }

    public List<PanelistDrive> getAll() {
        return panelistDriveRepository.findAll();
    }

    public PanelistDrive getById(Integer id) {
        return panelistDriveRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("PanelistDrive not found with id: " + id));
    }

    public PanelistDrive update(Integer id, PanelistDrive updated) {

        PanelistDrive existing = getById(id);

        if (updated.getDriveDay() != null &&
            updated.getDriveDay().getId() != null) {

            Integer driveDayId = updated.getDriveDay().getId();

            DriveDay driveDay = driveDayRepository.findById(driveDayId)
                    .orElseThrow(() ->
                            new RuntimeException("DriveDay not found with id: " + driveDayId));

            existing.setDriveDay(driveDay);
        }

        existing.setPanelistHR(updated.getPanelistHR());
        existing.setPanelistTechnical(updated.getPanelistTechnical());
        existing.setPanelistG13(updated.getPanelistG13());

        return panelistDriveRepository.save(existing);
    }

    public void delete(Integer id) {
        if (!panelistDriveRepository.existsById(id)) {
            throw new RuntimeException("PanelistDrive not found with id: " + id);
        }
        panelistDriveRepository.deleteById(id);
    }
}