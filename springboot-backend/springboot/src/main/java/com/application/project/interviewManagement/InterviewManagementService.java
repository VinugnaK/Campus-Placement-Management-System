package com.application.project.interviewManagement;

import com.application.project.Interview.Interview;
import com.application.project.Interview.InterviewRepository;
import com.application.project.InterviewRounds.InterviewRounds;
import com.application.project.InterviewRounds.InterviewRoundsRepository;
import com.application.project.InterviewStatus.InterviewStatus;
import com.application.project.InterviewStatus.InterviewStatusRepository;

import com.application.project.PanelistAvailability.PanelistAvailability;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;

import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.OnlineSlot.OnlineSlotRepository;

import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.StudentDriveJob.StudentDriveJobRepository;

import com.application.project.TierRound.TierRound;
import com.application.project.TierRound.TierRoundRepository;
import com.application.project.TierTotalRound.TierTotalRound;
import com.application.project.TierTotalRound.TierTotalRoundRepository;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.context.EmployeeContext;

import com.application.project.model.CurrentRoundResponse;
import com.application.project.model.WrittenTestEvaluationRequest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class InterviewManagementService {

    private final StudentDriveJobRepository studentDriveJobRepository;
    private final InterviewRepository interviewRepository;
    private final InterviewRoundsRepository interviewRoundsRepository;
    private final TierRoundRepository tierRoundRepository;
    private final TierTotalRoundRepository tierTotalRoundRepository;
    private final InterviewStatusRepository interviewStatusRepository;
    private final PanelistAvailabilityRepository panelistAvailabilityRepository;
    private final OnlineSlotRepository onlineSlotRepository;
    private final EmployeeRepository employeeRepository;

    public InterviewManagementService(
            StudentDriveJobRepository studentDriveJobRepository,
            InterviewRepository interviewRepository,
            InterviewRoundsRepository interviewRoundsRepository,
            TierRoundRepository tierRoundRepository,
            TierTotalRoundRepository tierTotalRoundRepository,
            InterviewStatusRepository interviewStatusRepository,
            PanelistAvailabilityRepository panelistAvailabilityRepository,
            OnlineSlotRepository onlineSlotRepository,
            EmployeeRepository employeeRepository
    ) {
        this.studentDriveJobRepository = studentDriveJobRepository;
        this.interviewRepository = interviewRepository;
        this.interviewRoundsRepository = interviewRoundsRepository;
        this.tierRoundRepository = tierRoundRepository;
        this.tierTotalRoundRepository = tierTotalRoundRepository;
        this.interviewStatusRepository = interviewStatusRepository;
        this.panelistAvailabilityRepository = panelistAvailabilityRepository;
        this.onlineSlotRepository = onlineSlotRepository;
        this.employeeRepository = employeeRepository;
    }

    // auth keliye function

    private Employee getLoggedInRecruiter() {

        Integer employeeId = EmployeeContext.get();
        System.out.println("DEBUG → Recruiter ID: " + employeeId);

        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        System.out.println("DEBUG → Role: " + emp.getEmployeeStatus().getDesignation());

        if (!"recruiter".equalsIgnoreCase(emp.getEmployeeStatus().getDesignation()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters allowed");

        return emp;
    }

    // written test marks

    @Transactional
    public void evaluateWrittenTest(Integer studentId, WrittenTestEvaluationRequest request) {

        getLoggedInRecruiter();

        System.out.println("DEBUG → Evaluating student: " + studentId);

        StudentDriveJob mapping = studentDriveJobRepository.findByStudent_Id(studentId)
                .stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mapping not found"));

        Interview interview = interviewRepository.findByStudentDriveJob(mapping);

        InterviewRounds round = interviewRoundsRepository
                .findByStudentDriveJob_IdAndDetailedRound_Id(
                        mapping.getId(),
                        interview.getCurrentRound().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Round not found"));
        if (round.getTotalScore() != null || 
        	    "Completed".equalsIgnoreCase(round.getInterviewStatus().getStatus())) {

        	    throw new ResponseStatusException(
        	        HttpStatus.BAD_REQUEST,
        	        "Marks already assigned. Cannot modify."
        	    );
        	}
        int total = request.getAptitude() + request.getLogical() + request.getNumerical();
        int percentage = (total * 100) / 300;

        System.out.println("DEBUG → Total: " + total + " Percentage: " + percentage);

        InterviewStatus completed = interviewStatusRepository.findByStatus("Completed").orElseThrow();
        InterviewStatus rejected = interviewStatusRepository.findByStatus("Rejected").orElseThrow();

        InterviewStatus finalStatus = (percentage >= 70) ? completed : rejected;

        round.setTotalScore(total);
        round.setDetailedScore("{aptitude:" + request.getAptitude() +
                ",logical:" + request.getLogical() +
                ",numerical:" + request.getNumerical() + "}");
        round.setInterviewStatus(finalStatus);

        interviewRoundsRepository.save(round);

        interview.setTotalMarks(total);
        interview.setTotalPercentage(percentage);
        interview.setInterviewStatus(finalStatus);

        interviewRepository.save(interview);

        if (percentage >= 70) {
            System.out.println("DEBUG → Creating next round...");
            createNextRound(interview);
        }
    }

    // automatic assignment of panelist 

    public void assignPanelist(Integer studDriveJobId) {

        System.out.println("DEBUG → Assigning panelist for SDJ: " + studDriveJobId);

        Interview interview = interviewRepository.findByStudentDriveJob_Id(studDriveJobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        StudentDriveJob mapping = interview.getStudentDriveJob();

        InterviewRounds round = interviewRoundsRepository
                .findByStudentDriveJob_IdAndDetailedRound_Id(
                        mapping.getId(),
                        interview.getCurrentRound().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String mode = mapping.getDriveJob().getDrive().getDriveType().getMode();
        Integer driveId = mapping.getDriveJob().getDrive().getId();

        System.out.println("DEBUG → Mode: " + mode + " DriveId: " + driveId);

        Random random = new Random();

        if ("ONLINE".equalsIgnoreCase(mode)) {

            List<OnlineSlot> validSlots = onlineSlotRepository.findAll()
                    .stream()
                    .filter(slot -> slot.getSlotDriveDay().getDriveDay().getDrive().getId().equals(driveId))
                    .collect(Collectors.toList());

            if (validSlots.isEmpty())
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No slots found");

            OnlineSlot selected = validSlots.get(random.nextInt(validSlots.size()));

            System.out.println("DEBUG → Slot Assigned: " + selected.getId());

            round.setOnlineSlot(selected);
            round.setPanelistAvailability(null);

            interview.setOnlineSlot(selected);
            interview.setPanelistAvailability(null);

        } else {

            System.out.println("DEBUG → Offline round, waiting for panelist");

            round.setOnlineSlot(null);
            round.setPanelistAvailability(null);

            interview.setOnlineSlot(null);
            interview.setPanelistAvailability(null);
        }

        interviewRoundsRepository.save(round);
        interviewRepository.save(interview);
    }

    // create a new round in interview, interviewrounds

    public void createNextRound(Interview interview) {

        System.out.println("DEBUG → Creating next round...");

        StudentDriveJob mapping = interview.getStudentDriveJob();

        if (mapping.getStudent() == null ||
            mapping.getStudent().getCollege() == null ||
            mapping.getStudent().getCollege().getTier() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "College tier is missing for this student"
            );
        }

        Integer tierId = mapping.getStudent().getCollege().getTier().getId();

        TierTotalRound tierTotal = tierTotalRoundRepository.findByTier_Id(tierId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tier total round configuration is missing for tierId " + tierId
                ));

        List<TierRound> rounds = tierRoundRepository
                .findByTierTotalRound_IdOrderByRoundOrderAsc(tierTotal.getId());

        if (rounds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tier rounds are not configured for tierId " + tierId
            );
        }

        TierRound current = rounds.stream()
                .filter(r -> r.getDetailedRound().getId()
                        .equals(interview.getCurrentRound().getId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Current round is not mapped in tier round configuration"
                ));

        if (current.getRoundOrder() >= tierTotal.getTotalRounds()) {
            InterviewStatus completed = interviewStatusRepository.findByStatus("Completed")
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Interview status 'Completed' is missing"
                    ));

            interview.setInterviewStatus(completed);
            interviewRepository.save(interview);
            return;
        }

        TierRound next = rounds.stream()
                .filter(r -> r.getRoundOrder() == current.getRoundOrder() + 1)
                .findFirst()
                .orElse(null);

        if (next == null) {
            InterviewStatus completed = interviewStatusRepository.findByStatus("Completed")
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Interview status 'Completed' is missing"
                    ));

            interview.setInterviewStatus(completed);
            interviewRepository.save(interview);
            return;
        }

        if (interviewRoundsRepository
                .findByStudentDriveJob_IdAndDetailedRound_Id(
                        mapping.getId(), next.getDetailedRound().getId())
                .isPresent()) return;

        InterviewStatus inProgress =
                interviewStatusRepository.findByStatus("In progress")
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Interview status 'In progress' is missing"
                        ));

        InterviewRounds newRound = new InterviewRounds();
        newRound.setStudentDriveJob(mapping);
        newRound.setDetailedRound(next.getDetailedRound());
        newRound.setInterviewStatus(inProgress);
        newRound.setTechSkillsRecommendation("NA");

        interviewRoundsRepository.save(newRound);

        interview.setCurrentRound(next.getDetailedRound());
        interview.setInterviewStatus(inProgress);

        interviewRepository.save(interview);

        assignPanelist(mapping.getId());
    }
}