package com.application.project.PanelistAvailability;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/panelist-availability")
public class PanelistAvailabilityController {

    @Autowired
    private PanelistAvailabilityService service;

    // CREATE
    @PostMapping
    public ResponseEntity<PanelistAvailability> create(
            @RequestBody PanelistAvailability availability) {
        return new ResponseEntity<>(service.save(availability), HttpStatus.CREATED);
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<PanelistAvailability>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<PanelistAvailability> getById(@PathVariable Integer id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<PanelistAvailability> update(
            @PathVariable Integer id,
            @RequestBody PanelistAvailability body) {

        return service.findById(id).map(existing -> {

            existing.setEmployee(body.getEmployee());
            existing.setDriveDay(body.getDriveDay());
            existing.setRemarks(body.getRemarks());

            return ResponseEntity.ok(service.save(existing));

        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
