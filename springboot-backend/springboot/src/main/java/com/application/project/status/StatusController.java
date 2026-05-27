package com.application.project.status;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    private final StatusService statusService;

    public StatusController(StatusService statusService) {
        this.statusService = statusService;
    }

    // Create
    @PostMapping
    public ResponseEntity<Status> createStatus(@RequestBody Status status) {
        return ResponseEntity.ok(statusService.createStatus(status));
    }

    // Get All
    @GetMapping
    public ResponseEntity<List<Status>> getAllStatuses() {
        return ResponseEntity.ok(statusService.getAllStatuses());
    }

    // Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<Status> getStatusById(@PathVariable Integer id) {
        return ResponseEntity.ok(statusService.getStatusById(id));
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<Status> updateStatus(@PathVariable Integer id,
                                               @RequestBody Status status) {
        return ResponseEntity.ok(statusService.updateStatus(id, status));
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStatus(@PathVariable Integer id) {
        statusService.deleteStatus(id);
        return ResponseEntity.ok("Status deleted successfully");
    }
}


