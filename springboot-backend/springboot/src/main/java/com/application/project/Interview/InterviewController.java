package com.application.project.Interview;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/interviews")
public class InterviewController {

    private final InterviewService service;

    public InterviewController(InterviewService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Interview> create(@RequestBody Interview interview) {
        return new ResponseEntity<>(service.save(interview), HttpStatus.CREATED);
    }

    // READ ALL
    @GetMapping
    public List<Interview> getAll() {
        return service.getAll();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public Interview getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public Interview update(
            @PathVariable Integer id,
            @RequestBody Interview body) {

        Interview existing = service.getById(id);

        existing.setStudentDriveJob(body.getStudentDriveJob());
        existing.setCurrentRound(body.getCurrentRound());
        existing.setInterviewStatus(body.getInterviewStatus());
        existing.setInterviewLink(body.getInterviewLink());
        existing.setHeLink(body.getHeLink());
        existing.setTotalMarks(body.getTotalMarks());
        existing.setTotalPercentage(body.getTotalPercentage());
        existing.setPanelistAvailability(body.getPanelistAvailability());
        existing.setOnlineSlot(body.getOnlineSlot());

        return service.save(existing);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
