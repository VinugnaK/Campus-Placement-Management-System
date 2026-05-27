package com.application.project.PostDrive;

import com.application.project.model.CreateOfflineDriveRequest;
import com.application.project.model.CreateOnlineDriveRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
//optional
@RestController
@RequestMapping("/recruiter/drives")
public class RecruiterPostDriveController {

    private final RecruiterPostDriveFacadeService facadeService;

    public RecruiterPostDriveController(
            RecruiterPostDriveFacadeService facadeService) {
        this.facadeService = facadeService;
    }

    
    @PostMapping("/offline")
    public ResponseEntity<Void> createOfflineDrive(
            @RequestBody CreateOfflineDriveRequest request) {

        facadeService.createDrive(request);
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/online")
    public ResponseEntity<Void> createOnlineDrive(
            @RequestBody CreateOnlineDriveRequest request) {

        facadeService.createDrive(request);
        return ResponseEntity.status(201).build();
    }
}