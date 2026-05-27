package com.application.project.StudentReg;

import com.application.project.api.StudentrApi;
import com.application.project.model.RegisterStudentRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class StudRegController implements StudentrApi {

    private final StudRegService service;   

    public StudRegController(StudRegService service) {   
        this.service = service;
    }

    @Override
 // Change 'registerStudent' to match your new JSON operationId exactly
 public ResponseEntity<Void> registerStudent(RegisterStudentRequest request) {
     service.registerStudent(request);
     return ResponseEntity.status(201).build();
 }
}