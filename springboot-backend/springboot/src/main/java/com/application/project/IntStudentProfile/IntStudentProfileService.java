package com.application.project.IntStudentProfile;

import com.application.project.Student.Student;
import com.application.project.Student.StudentRepository;
import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.StudentDriveJob.StudentDriveJobRepository;
import com.application.project.InterviewRounds.InterviewRounds;
import com.application.project.InterviewRounds.InterviewRoundsRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.math.BigDecimal;
import java.net.URI;

@Service
public class IntStudentProfileService {

    private final StudentRepository studentRepo;
    private final StudentDriveJobRepository studentDriveJobRepo;
    private final InterviewRoundsRepository interviewRoundsRepo;
    private final EmployeeRepository employeeRepo;

    public IntStudentProfileService(
            StudentRepository studentRepo,
            StudentDriveJobRepository studentDriveJobRepo,
            InterviewRoundsRepository interviewRoundsRepo,
            EmployeeRepository employeeRepo
    ) {
        this.studentRepo = studentRepo;
        this.studentDriveJobRepo = studentDriveJobRepo;
        this.interviewRoundsRepo = interviewRoundsRepo;
        this.employeeRepo = employeeRepo;
    }

    public StudentProfileResponse getStudentProfile(Integer studentId) {

        // STUDENT 
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        // profile
        StudentProfileResponse res = new StudentProfileResponse();

        res.setStudentId(student.getId());
        res.setFirstName(student.getFirstName());
        res.setLastName(student.getLastName());

        if (student.getGender() != null)
            res.setGender(
                    StudentProfileResponse.GenderEnum.fromValue(student.getGender())
            );

        // resume link 
        if (student.getResumeLink() != null)
            res.setResumeLink(
                    URI.create(student.getResumeLink())
            );

        res.setEmail(student.getEmail());
        res.setPhoneNumber(student.getPhoneNumber());
        res.setRollNo(student.getRollNo());
        res.setBatch(student.getBatch());

        // cgpa
        res.setCgpa(student.getCgpa());

        res.setCollegeName(student.getCollege().getName());

        if (student.getCollege().getTier() != null)
            res.setCollegeTier(
                    String.valueOf(student.getCollege().getTier().getTierNumber())
            );

        res.setCourseName(student.getCourse().getCourseName());
        res.setStreamName(student.getStream().getStreamName());

        if (student.getTenthPercent() != null)
            res.setTenthPercent(
                    BigDecimal.valueOf(student.getTenthPercent())
            );

        if (student.getTwelfthPercent() != null)
            res.setTwelfthPercent(
                    BigDecimal.valueOf(student.getTwelfthPercent())
            );

        res.setTenthYearOfPassing(student.getTenthYearOfPassing());
        res.setTwelfthYearOfPassing(student.getTwelfthYearOfPassing());
        res.setCurrentBacklogs(student.getCurrentBacklogs());

        // timeline 
        List<StudentDriveJob> mappings =
                studentDriveJobRepo.findByStudent_Id(studentId);

        List<InterviewRoundDetails> timeline = new ArrayList<>();

        for (StudentDriveJob mapping : mappings) {

            List<InterviewRounds> rounds =
                    interviewRoundsRepo.findByStudentDriveJob_Id(mapping.getId());

            for (InterviewRounds r : rounds) {

                InterviewRoundDetails detail = new InterviewRoundDetails();

                // round name
                if (r.getDetailedRound() != null)
                    detail.setRoundName(
                            r.getDetailedRound().getRoundName()
                    );

             // interviewer
                if (r.getOnlineSlot() != null &&
                        r.getOnlineSlot().getEmployee() != null) {

                    detail.setInterviewerName(
                            r.getOnlineSlot()
                                    .getEmployee()
                                    .getName()
                    );

                } else if (r.getPanelistAvailability() != null &&
                        r.getPanelistAvailability().getEmployee() != null)

                    detail.setInterviewerName(
                            r.getPanelistAvailability()
                                    .getEmployee()
                                    .getName()
                    );

                // interview date
                if (r.getOnlineSlot() != null &&
                        r.getOnlineSlot().getSlotDriveDay() != null &&
                        r.getOnlineSlot().getSlotDriveDay().getDriveDay() != null)

                    detail.setDate(
                            r.getOnlineSlot()
                                    .getSlotDriveDay()
                                    .getDriveDay()
                                    .getDates()
                    );

                else if (r.getPanelistAvailability() != null &&
                        r.getPanelistAvailability().getDriveDay() != null)

                    detail.setDate(
                            r.getPanelistAvailability()
                                    .getDriveDay()
                                    .getDates()
                    );
                // status
                if (r.getInterviewStatus() != null)
                    detail.setStatus(
                            InterviewRoundDetails.StatusEnum.fromValue(
                                    r.getInterviewStatus().getStatus()
                            )
                    );

                // feedback
                detail.setFeedback(r.getFeedback());

                // restrict scores to Written Exam
                if (r.getDetailedScore() != null &&
                    r.getDetailedRound() != null &&
                    "Written Exam".equalsIgnoreCase(r.getDetailedRound().getRoundName())) {

                    String raw = r.getDetailedScore();
                    RoundScores scores = new RoundScores();

                    try {
                        raw = raw.replace("{", "").replace("}", "");
                        String[] parts = raw.split(",");

                        for (String part : parts) {
                            String[] kv = part.split(":");

                            if (kv.length == 2) {
                                String key = kv[0].trim();
                                BigDecimal value = new BigDecimal(kv[1].trim());

                                switch (key) {
                                    case "aptitude":
                                        scores.setAptitudeScore(value);
                                        break;
                                    case "logical":
                                        scores.setLogicalScore(value);
                                        break;
                                    case "numerical":
                                        scores.setNumericalScore(value);
                                        break;
                                }
                            }
                        }

                        detail.setScores(scores);

                    } catch (Exception e) {
                        detail.setScores(null);
                    }
                }

                timeline.add(detail);
            }
        }

        res.setInterviewTimeline(timeline);

        return res;
    }
}