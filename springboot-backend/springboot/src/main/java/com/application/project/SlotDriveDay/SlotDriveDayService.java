package com.application.project.SlotDriveDay;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SlotDriveDayService {

    private final SlotDriveDayRepository repository;

    public SlotDriveDayService(SlotDriveDayRepository repository) {
        this.repository = repository;
    }

    public SlotDriveDay create(SlotDriveDay slotDriveDay) {
        return repository.save(slotDriveDay);
    }

    public List<SlotDriveDay> getAll() {
        return repository.findAll();
    }

    public SlotDriveDay getById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("SlotDriveDay not found with id: " + id));
    }

    public SlotDriveDay update(Integer id, SlotDriveDay updated) {
        SlotDriveDay existing = getById(id);

        existing.setDriveDay(updated.getDriveDay());
        existing.setSlot(updated.getSlot());

        return repository.save(existing);
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
