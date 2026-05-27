package com.application.project.InterviewRounds;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/interview-rounds")
public class InterviewRoundsController {

    private final InterviewRoundsService service;

    public InterviewRoundsController(InterviewRoundsService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<InterviewRounds> create(@RequestBody InterviewRounds interviewRounds) {
        return new ResponseEntity<>(service.save(interviewRounds), HttpStatus.CREATED);
    }

    // READ ALL
    @GetMapping
    public List<InterviewRounds> getAll() {
        return service.getAll();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public InterviewRounds getById(@PathVariable Integer id) {
        return service.getById(id);
    }

    // READ BY STUDENT DRIVE JOB
    @GetMapping("/student-drive-job/{id}")
    public List<InterviewRounds> getByStudentDriveJob(@PathVariable Integer id) {
        return service.getByStudentDriveJob(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public InterviewRounds update(
            @PathVariable Integer id,
            @RequestBody InterviewRounds body) {

        InterviewRounds existing = service.getById(id);

        existing.setStudentDriveJob(body.getStudentDriveJob());
        existing.setDetailedRound(body.getDetailedRound());          // roundId fk
        existing.setTotalScore(body.getTotalScore());
        existing.setFeedback(body.getFeedback());
        existing.setInterviewStatus(body.getInterviewStatus());
        existing.setDetailedScore(body.getDetailedScore());
        existing.setTechSkillsRecommendation(body.getTechSkillsRecommendation());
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
