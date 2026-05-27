package com.application.project.panelistMyInterviewFeedbacks;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.InterviewRounds.InterviewRounds;
import com.application.project.InterviewRounds.InterviewRoundsRepository;
import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.StudentDriveJob.StudentDriveJobRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class PanelistMyInterviewFeedbacksService {

    private final EmployeeRepository employeeRepository;
    private final InterviewRoundsRepository interviewRoundsRepository;
    private final StudentDriveJobRepository studentDriveJobRepository;

    public PanelistMyInterviewFeedbacksService(
            EmployeeRepository employeeRepository,
            InterviewRoundsRepository interviewRoundsRepository,
            StudentDriveJobRepository studentDriveJobRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.interviewRoundsRepository = interviewRoundsRepository;
        this.studentDriveJobRepository = studentDriveJobRepository;
    }

    // auth
    private Integer getPanelistId() {

        Integer empId = EmployeeContext.get();

        if (empId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        if (!"pannelist".equalsIgnoreCase(emp.getEmployeeStatus().getDesignation()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only panelists allowed");

        return empId;
    }

    
    public PanelistInterviewListResponse getMyInterviews() {

        Integer empId = getPanelistId();

        List<InterviewRounds> allRounds = interviewRoundsRepository.findAll();
        List<PanelistInterviewView> result = new ArrayList<>();

        for (InterviewRounds round : allRounds) {

            boolean isMine = false;

            if (round.getOnlineSlot() != null &&
                round.getOnlineSlot().getEmployee().getId().equals(empId)) {
                isMine = true;
            }

            if (round.getPanelistAvailability() != null &&
                round.getPanelistAvailability().getEmployee().getId().equals(empId)) {
                isMine = true;
            }

            if (!isMine) continue;

            StudentDriveJob mapping = round.getStudentDriveJob();

            PanelistInterviewView view = new PanelistInterviewView();

            view.setStudentId(mapping.getStudent().getId());
            view.setStudentName(mapping.getStudent().getFirstName() + " " +
                                mapping.getStudent().getLastName());
            view.setEmail(mapping.getStudent().getEmail());

            view.setCollegeName(mapping.getStudent().getCollege().getName());
            view.setCollegeTier(
                    mapping.getStudent().getCollege().getTier().getId()
            );

            view.setRoundName(round.getDetailedRound().getRoundName());

            // date+slot
            if (round.getOnlineSlot() != null) {

                view.setDate(
                        round.getOnlineSlot()
                             .getSlotDriveDay()
                             .getDriveDay()
                             .getDates()
                );

                SlotDetails slotDto = new SlotDetails();
                SlotDetailsDriveDay driveDay = new SlotDetailsDriveDay();

                driveDay.setDriveDate(
                        round.getOnlineSlot()
                             .getSlotDriveDay()
                             .getDriveDay()
                             .getDates()
                );

                driveDay.setStartTime(
                        round.getOnlineSlot()
                             .getSlotDriveDay()
                             .getSlot()
                             .getStartTime()
                             .toString()
                );

                driveDay.setEndTime(
                        round.getOnlineSlot()
                             .getSlotDriveDay()
                             .getSlot()
                             .getEndTime()
                             .toString()
                );

                slotDto.setDriveDay(driveDay);

                view.setSlot(slotDto);   

            } else {

                view.setDate(
                        round.getPanelistAvailability()
                             .getDriveDay()
                             .getDates()
                );

                view.setSlot(null);  
            }

            view.setInterviewStatus(
                    PanelistInterviewView.InterviewStatusEnum
                            .fromValue(round.getInterviewStatus().getStatus())
            );

            view.setFeedback(round.getFeedback());
            view.setTechSkillsRecommendation(round.getTechSkillsRecommendation());

            result.add(view);
        }

        PanelistInterviewListResponse response = new PanelistInterviewListResponse();
        response.setInterviews(result);

        return response;
    }

    public PanelistFeedbackResponse getFeedbackByStudent(Integer studentId) {

        Integer empId = getPanelistId();

        StudentDriveJob mapping = studentDriveJobRepository
                .findByStudent_Id(studentId)
                .stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        List<InterviewRounds> rounds =
                interviewRoundsRepository.findByStudentDriveJob_Id(mapping.getId());

        InterviewRounds myRound = rounds.stream()
                .filter(r ->
                        (r.getOnlineSlot() != null &&
                         r.getOnlineSlot().getEmployee().getId().equals(empId))
                        ||
                        (r.getPanelistAvailability() != null &&
                         r.getPanelistAvailability().getEmployee().getId().equals(empId))
                )
                .sorted((r1, r2) -> r2.getId() - r1.getId())
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your interview"));

        PanelistFeedbackResponse res = new PanelistFeedbackResponse();

        res.setRoundName(myRound.getDetailedRound().getRoundName());

        if (myRound.getOnlineSlot() != null) {

            res.setDate(
                    myRound.getOnlineSlot()
                           .getSlotDriveDay()
                           .getDriveDay()
                           .getDates()
            );

            SlotDetails slotDto = new SlotDetails();
            SlotDetailsDriveDay driveDay = new SlotDetailsDriveDay();

            driveDay.setDriveDate(
                    myRound.getOnlineSlot()
                           .getSlotDriveDay()
                           .getDriveDay()
                           .getDates()
            );

            driveDay.setStartTime(
                    myRound.getOnlineSlot()
                           .getSlotDriveDay()
                           .getSlot()
                           .getStartTime()
                           .toString()
            );

            driveDay.setEndTime(
                    myRound.getOnlineSlot()
                           .getSlotDriveDay()
                           .getSlot()
                           .getEndTime()
                           .toString()
            );

            slotDto.setDriveDay(driveDay);

            res.setSlot(slotDto); 

        } else {

            res.setDate(
                    myRound.getPanelistAvailability()
                           .getDriveDay()
                           .getDates()
            );

            res.setSlot(null);  
        }

        res.setInterviewStatus(
                PanelistFeedbackResponse.InterviewStatusEnum
                        .fromValue(myRound.getInterviewStatus().getStatus())
        );

        res.setFeedback(myRound.getFeedback());
        res.setTechSkillsRecommendation(myRound.getTechSkillsRecommendation());

        return res;
    }
}