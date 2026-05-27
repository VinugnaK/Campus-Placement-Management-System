package com.application.project.StudentListFromDrive;

import com.application.project.api.StudentListFromDriveApi;
import com.application.project.model.DriveStudentResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE)
public class StudentListFromDriveController implements StudentListFromDriveApi {

    private final StudentListFromDriveService service;

    public StudentListFromDriveController(StudentListFromDriveService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<List<DriveStudentResponse>> getStudentsByDriveId(Long driveId) {
        List<DriveStudentResponse> response = service.getStudentsByDriveId(driveId);

        return ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }
}