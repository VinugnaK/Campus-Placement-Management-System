package com.application.project.DriveDay;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DriveDayService {

    private final DriveDayRepository driveDayRepository;
    private final DriveRepository driveRepository;

    public DriveDayService(DriveDayRepository driveDayRepository,
                           DriveRepository driveRepository) {
        this.driveDayRepository = driveDayRepository;
        this.driveRepository = driveRepository;
    }

    // CREATE
    public DriveDay create(Integer driveId, LocalDate date) {
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() ->
                        new RuntimeException("Drive not found with id: " + driveId)
                );

        DriveDay driveDay = new DriveDay();
        driveDay.setDrive(drive);
        driveDay.setDates(date);

        return driveDayRepository.save(driveDay);
    }

    // READ by ID
    public DriveDay getById(Integer id) {
        return driveDayRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("DriveDay not found with id: " + id)
                );
    }

    // READ ALL
    public List<DriveDay> getAll() {
        return driveDayRepository.findAll();
    }

    // UPDATE
    public DriveDay update(Integer id, Integer driveId, LocalDate date) {
        DriveDay existing = getById(id);

        if (driveId != null) {
            Drive drive = driveRepository.findById(driveId)
                    .orElseThrow(() ->
                            new RuntimeException("Drive not found with id: " + driveId)
                    );
            existing.setDrive(drive);
        }

        if (date != null) {
            existing.setDates(date);
        }

        return driveDayRepository.save(existing);
    }

    // DELETE
    public void delete(Integer id) {
        driveDayRepository.deleteById(id);
    }
    public DriveDay create(DriveDay driveDay) {

        // extract values from object
        Integer driveId = driveDay.getDrive().getId();
        LocalDate date = driveDay.getDates();

        // reuse existing logic
        return create(driveId, date);
    }

}
