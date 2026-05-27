package com.application.project.DriveDay;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/drive-days")
public class DriveDayController {

    private final DriveDayService driveDayService;

    // ✅ Constructor injection
    public DriveDayController(DriveDayService driveDayService) {
        this.driveDayService = driveDayService;
    }

    // ================= CREATE =================
    @PostMapping
    public DriveDay create(@Valid @RequestBody DriveDay driveDay) {
        return driveDayService.create(driveDay);
    }

    // ================= READ BY ID =================
    @GetMapping("/{id}")
    public DriveDay getById(@PathVariable Integer id) {
        return driveDayService.getById(id);
    }

    // ================= READ ALL =================
    @GetMapping
    public List<DriveDay> getAll() {
        return driveDayService.getAll();
    }

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public DriveDay update(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer driveId,
            @RequestParam(required = false) LocalDate date) {

        return driveDayService.update(id, driveId, date);
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        driveDayService.delete(id);
    }
}
