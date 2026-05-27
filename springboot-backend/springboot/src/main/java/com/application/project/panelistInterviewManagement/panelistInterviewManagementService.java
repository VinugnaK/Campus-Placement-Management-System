package com.application.project.panelistInterviewManagement;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.Interview.Interview;
import com.application.project.Interview.InterviewRepository;
import com.application.project.InterviewRounds.InterviewRounds;
import com.application.project.InterviewRounds.InterviewRoundsRepository;
import com.application.project.InterviewStatus.InterviewStatus;
import com.application.project.InterviewStatus.InterviewStatusRepository;
import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.PanelistAvailability.PanelistAvailability;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;
import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.StudentDriveJob.StudentDriveJobRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.GiveFeedbackRequest;
import com.application.project.model.GiveFeedbackResponse;
import com.application.project.interviewManagement.InterviewManagementService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class panelistInterviewManagementService {

    private final StudentDriveJobRepository studentDriveJobRepository;
    private final InterviewRepository interviewRepository;
    private final InterviewRoundsRepository interviewRoundsRepository;
    private final InterviewStatusRepository interviewStatusRepository;
    private final PanelistAvailabilityRepository panelistAvailabilityRepository;
    private final EmployeeRepository employeeRepository;
    private final InterviewManagementService interviewManagementService;

    public panelistInterviewManagementService(
            StudentDriveJobRepository studentDriveJobRepository,
            InterviewRepository interviewRepository,
            InterviewRoundsRepository interviewRoundsRepository,
            InterviewStatusRepository interviewStatusRepository,
            PanelistAvailabilityRepository panelistAvailabilityRepository,
            EmployeeRepository employeeRepository,
            InterviewManagementService interviewManagementService
    ) {
        this.studentDriveJobRepository = studentDriveJobRepository;
        this.interviewRepository = interviewRepository;
        this.interviewRoundsRepository = interviewRoundsRepository;
        this.interviewStatusRepository = interviewStatusRepository;
        this.panelistAvailabilityRepository = panelistAvailabilityRepository;
        this.employeeRepository = employeeRepository;
        this.interviewManagementService = interviewManagementService;
    }

    // START INTERVIEW 

    @Transactional
    public void startInterview(Integer studentId) {

        // 🔐 AUTH (UPDATED)
        Integer empId = EmployeeContext.get();
        if (empId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"pannelist".equalsIgnoreCase(emp.getEmployeeStatus().getDesignation())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only panelists allowed");
        }

        System.out.println("DEBUG → Start Interview | studentId: " + studentId);

        StudentDriveJob mapping = studentDriveJobRepository
                .findByStudent_Id(studentId)
                .stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mapping not found"));

        Interview interview = interviewRepository.findByStudentDriveJob(mapping);
        if (interview == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview not found");

        InterviewRounds round = interviewRoundsRepository
                .findByStudentDriveJob_IdAndDetailedRound_Id(
                        mapping.getId(),
                        interview.getCurrentRound().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Round not found"));

        String mode = mapping.getDriveJob().getDrive().getDriveType().getMode();
        System.out.println("DEBUG → Mode: " + mode);

        //  ONLINE 
        if ("ONLINE".equalsIgnoreCase(mode)) {

            OnlineSlot slot = round.getOnlineSlot();

            System.out.println("DEBUG → Slot empId: " +
                    (slot != null ? slot.getEmployee().getId() : "NULL"));

            if (slot == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No slot assigned");

            if (!slot.getEmployee().getId().equals(empId))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your interview");
        }

        //  OFFLINE 
        else {

            Integer driveId = mapping.getDriveJob().getDrive().getId();

            InterviewRounds lockedRound =
                    interviewRoundsRepository.findById(round.getId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

            if (lockedRound.getPanelistAvailability() == null) {

                PanelistAvailability availability =
                        panelistAvailabilityRepository.findByEmployee_Id(empId)
                                .stream()
                                .filter(pa -> pa.getDriveDay().getDrive().getId().equals(driveId))
                                .findFirst()
                                .orElseThrow(() ->
                                        new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                                "Panelist not assigned to this drive"));

                round.setPanelistAvailability(availability);
                interviewRoundsRepository.save(round);

                interview.setPanelistAvailability(availability);
                interviewRepository.save(interview);

            } else {
                if (!lockedRound.getPanelistAvailability().getEmployee().getId().equals(empId)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Already taken by another panelist");
                }
            }
        }
    }

    //  GIVE FEEDBACK

    @Transactional
    public GiveFeedbackResponse giveFeedback(Integer studentId, GiveFeedbackRequest request) {

      
        Integer empId = EmployeeContext.get();
        if (empId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"pannelist".equalsIgnoreCase(emp.getEmployeeStatus().getDesignation())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only panelists allowed");
        }

        System.out.println("DEBUG → Feedback | studentId: " + studentId);

        StudentDriveJob mapping = studentDriveJobRepository
                .findByStudent_Id(studentId)
                .stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mapping not found"));

        Interview interview = interviewRepository.findByStudentDriveJob(mapping);
        if (interview == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview not found");

        InterviewRounds round = interviewRoundsRepository
                .findByStudentDriveJob_IdAndDetailedRound_Id(
                        mapping.getId(),
                        interview.getCurrentRound().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Round not found"));

        String mode = mapping.getDriveJob().getDrive().getDriveType().getMode();

        // ================= VALIDATION =================

        if ("ONLINE".equalsIgnoreCase(mode)) {

            OnlineSlot slot = round.getOnlineSlot();

            System.out.println("DEBUG → Slot empId: " +
                    (slot != null ? slot.getEmployee().getId() : "NULL"));

            if (slot == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No slot assigned");

            if (!slot.getEmployee().getId().equals(empId))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not assigned panelist");
        }

        else {
            if (round.getPanelistAvailability() == null ||
                !round.getPanelistAvailability().getEmployee().getId().equals(empId)) {

                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Start interview first");
            }
        }

        //  SAVE 

        InterviewStatus status = interviewStatusRepository
                .findById(request.getInterviewStatusId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status"));

        round.setFeedback(request.getFeedback());
        round.setTechSkillsRecommendation(request.getTechSkillsRecommendation());
        round.setInterviewStatus(status);

        interviewRoundsRepository.save(round);
        interview.setInterviewStatus(status);
        interviewRepository.save(interview);

        boolean next = false;

        if ("Completed".equalsIgnoreCase(status.getStatus())) {
            System.out.println("DEBUG → Trigger next round");
            interviewManagementService.createNextRound(interview);
            next = true;
        }

        GiveFeedbackResponse res = new GiveFeedbackResponse();
        res.setMessage("Feedback submitted");
        res.setNextRoundCreated(next);

        return res;
    }
}