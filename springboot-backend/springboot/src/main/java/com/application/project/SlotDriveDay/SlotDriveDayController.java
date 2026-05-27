package com.application.project.SlotDriveDay;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/slotdrivedays")
public class SlotDriveDayController {

    private final SlotDriveDayService service;

    public SlotDriveDayController(SlotDriveDayService service) {
        this.service = service;
    }

    // ========== CREATE ==========
    @PostMapping
    public SlotDriveDay create(@Valid @RequestBody SlotDriveDay slotDriveDay) {
        return service.create(slotDriveDay);
    }

    // ========== READ BY ID ==========
    @GetMapping("/{id}")
    public SlotDriveDay getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    // ========== READ ALL ==========
    @GetMapping
    public List<SlotDriveDay> getAll() {
        return service.getAll();
    }

    // ========== DELETE ==========
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
