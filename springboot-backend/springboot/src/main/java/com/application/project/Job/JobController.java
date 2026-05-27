package com.application.project.Job;

import com.application.project.api.JobApi;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
public class JobController implements JobApi {

    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<List<com.application.project.model.Job>> fetchAllJobDetails(String search, Integer tierId) {
        return ResponseEntity.ok(service.getAllJobs(search, tierId));
    }

    @Override
    public ResponseEntity<com.application.project.model.Job> registerNewJob(com.application.project.model.Job jobModel) {
        return new ResponseEntity<>(service.createJob(jobModel), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<com.application.project.model.Job> findJobInformation(Integer id) {
        return ResponseEntity.ok(service.getJobById(id));
    }

    @Override
    public ResponseEntity<com.application.project.model.Job> updateJobDetails(Integer id, com.application.project.model.Job jobModel) {
        return ResponseEntity.ok(service.updateJob(id, jobModel));
    }

    @Override
    public ResponseEntity<Void> removeJobById(Integer id) {
        try {
            // This will only succeed if the job has NO entries in the drivejob table.
            // If it is "Fixed" data already in use, the DB will block it.
            service.deleteJob(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            // 409 Conflict is the correct status when a DB constraint prevents the action.
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, 
                "Cannot delete: This Job is a fixed record currently linked to one or more drives."
            );
        }
    }
}