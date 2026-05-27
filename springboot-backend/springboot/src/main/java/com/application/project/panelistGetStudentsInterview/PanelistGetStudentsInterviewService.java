package com.application.project.panelistGetStudentsInterview;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.PanelistAvailability.PanelistAvailability;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;
import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.StudentDriveJob.StudentDriveJobRepository;
import com.application.project.Interview.Interview;
import com.application.project.Interview.InterviewRepository;
import com.application.project.InterviewRounds.InterviewRounds;
import com.application.project.InterviewRounds.InterviewRoundsRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.PanelistStudentListResponse;
import com.application.project.model.PanelistStudentView;

import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PanelistGetStudentsInterviewService {

    private final EmployeeRepository employeeRepository;
    private final StudentDriveJobRepository studentDriveJobRepository;
    private final InterviewRepository interviewRepository;
    private final InterviewRoundsRepository interviewRoundsRepository;
    private final PanelistAvailabilityRepository panelistAvailabilityRepository;

    public PanelistGetStudentsInterviewService(
            EmployeeRepository employeeRepository,
            StudentDriveJobRepository studentDriveJobRepository,
            InterviewRepository interviewRepository,
            InterviewRoundsRepository interviewRoundsRepository,
            PanelistAvailabilityRepository panelistAvailabilityRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.studentDriveJobRepository = studentDriveJobRepository;
        this.interviewRepository = interviewRepository;
        this.interviewRoundsRepository = interviewRoundsRepository;
        this.panelistAvailabilityRepository = panelistAvailabilityRepository;
    }

    // auth
    private Employee getLoggedInPanelist() {

        Integer empId = EmployeeContext.get();

        if (empId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        // DB spelling
        if (!"pannelist".equalsIgnoreCase(emp.getEmployeeStatus().getDesignation())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only panelists allowed");
        }

        return emp;
    }

    
    public PanelistStudentListResponse getStudentsForDrive(Integer driveId) {

        Employee panelist = getLoggedInPanelist();
        Integer empId = panelist.getId();

        // Fetch students in drive
        List<StudentDriveJob> mappings =
                studentDriveJobRepository.findByDriveJob_Drive_Id(driveId);

        if (mappings.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No students found");
        }

        // Detect mode
        String mode = mappings.get(0)
                .getDriveJob()
                .getDrive()
                .getDriveType()
                .getMode();

        List<PanelistStudentView> studentViews = new ArrayList<>();

      
        Set<Integer> offlineDriveIds = new HashSet<>();

        List<PanelistAvailability> availabilityList =
                panelistAvailabilityRepository.findByEmployee_Id(empId);

        for (PanelistAvailability pa : availabilityList) {
            if (pa.getDriveDay() != null && pa.getDriveDay().getDrive() != null) {
                offlineDriveIds.add(pa.getDriveDay().getDrive().getId());
            }
        }

        for (StudentDriveJob mapping : mappings) {

            Interview interview = interviewRepository.findByStudentDriveJob(mapping);
            if (interview == null) continue;

            InterviewRounds round = interviewRoundsRepository
                    .findByStudentDriveJob_IdAndDetailedRound_Id(
                            mapping.getId(),
                            interview.getCurrentRound().getId()
                    ).orElse(null);

            if (round == null) continue;

            // online
            if ("ONLINE".equalsIgnoreCase(mode)) {

                if (round.getOnlineSlot() == null ||
                    round.getOnlineSlot().getEmployee() == null ||
                    !round.getOnlineSlot().getEmployee().getId().equals(empId)) {

                    continue;
                }
            }

            // offline
            else {
                if (!offlineDriveIds.contains(driveId)) {
                    continue;
                }
            }

            // response
            PanelistStudentView view = new PanelistStudentView();
            
            view.setStudentId(mapping.getStudent().getId());
            view.setStudentName(
                    mapping.getStudent().getFirstName() + " " +
                    mapping.getStudent().getLastName()
            );

            view.setEmail(mapping.getStudent().getEmail());

            view.setCurrentRound(
                    interview.getCurrentRound() != null
                            ? interview.getCurrentRound().getRoundName()
                            : "NA"
            );

            view.setInterviewStatus(
                    interview.getInterviewStatus() != null
                            ? interview.getInterviewStatus().getStatus()
                            : "NA"
            );

            
            view.setOnlineSlotId(
                    round.getOnlineSlot() != null
                            ? JsonNullable.of(round.getOnlineSlot().getId())
                            : JsonNullable.undefined()
            );

            studentViews.add(view);
        }

        PanelistStudentListResponse response = new PanelistStudentListResponse();
        response.setDriveId(driveId);
        response.setDriveType(mode);
        response.setStudents(studentViews);

        return response;
    }
}