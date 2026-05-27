//student registering for a drive
package com.application.project.StudentReg;

import com.application.project.Student.*;
import com.application.project.StudentDriveJob.*;
import com.application.project.college.*;
import com.application.project.collegedrive.*;
import com.application.project.Course.*;
import com.application.project.DetailedRound.DetailedRound;
import com.application.project.Stream.*;
import com.application.project.Job.*;
import com.application.project.DriveJob.*;
import com.application.project.context.EmployeeContext;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.model.RegisterStudentRequest;
import com.application.project.status.Status;
import com.application.project.status.StatusRepository;
import com.application.project.Interview.*;
import com.application.project.InterviewRounds.*;
import com.application.project.InterviewStatus.*;
import com.application.project.TierRound.*;
import com.application.project.TierTotalRound.*;
import com.application.project.tier.Tier;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class StudRegService {

    private final StatusRepository statusRepository;
    private final StudentRepository studentRepo;
    private final CollegeRepository collegeRepo;
    private final CollegeDriveRepository collegeDriveRepo;
    private final CourseRepository courseRepo;
    private final StreamRepository streamRepo;
    private final JobRepository jobRepo;
    private final DriveJobRepository driveJobRepo;
    private final StudentDriveJobRepository studentDriveJobRepo;
    private final EmployeeRepository employeeRepository;
    private final InterviewRepository interviewRepo;
    private final InterviewRoundsRepository interviewRoundsRepo;
    private final InterviewStatusRepository interviewStatusRepo;
    private final TierTotalRoundRepository tierTotalRoundRepo;
    private final TierRoundRepository tierRoundRepo;

    public StudRegService(
            StudentRepository studentRepo,
            CollegeRepository collegeRepo,
            CollegeDriveRepository collegeDriveRepo,
            CourseRepository courseRepo,
            StreamRepository streamRepo,
            JobRepository jobRepo,
            DriveJobRepository driveJobRepo,
            StudentDriveJobRepository studentDriveJobRepo,
            EmployeeRepository employeeRepository,
            InterviewRepository interviewRepo,
            InterviewRoundsRepository interviewRoundsRepo,
            InterviewStatusRepository interviewStatusRepo,
            TierTotalRoundRepository tierTotalRoundRepo,
            TierRoundRepository tierRoundRepo,
            StatusRepository statusRepository
    ) {
        this.studentRepo = studentRepo;
        this.statusRepository = statusRepository;
        this.collegeRepo = collegeRepo;
        this.collegeDriveRepo = collegeDriveRepo;
        this.courseRepo = courseRepo;
        this.streamRepo = streamRepo;
        this.jobRepo = jobRepo;
        this.driveJobRepo = driveJobRepo;
        this.studentDriveJobRepo = studentDriveJobRepo;
        this.employeeRepository = employeeRepository;
        this.interviewRepo = interviewRepo;
        this.interviewRoundsRepo = interviewRoundsRepo;
        this.interviewStatusRepo = interviewStatusRepo;
        this.tierTotalRoundRepo = tierTotalRoundRepo;
        this.tierRoundRepo = tierRoundRepo;
    }

    @Transactional
    public void registerStudent(RegisterStudentRequest req) {

        // 1. AUTH CHECK
        Integer employeeId = EmployeeContext.get();
        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee creator = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"recruiter".equalsIgnoreCase(creator.getEmployeeStatus().getDesignation()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters can register students");

        // 2. DUPLICATE CHECK
        if (studentRepo.existsByEmail(req.getEmail()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student already exists with email");

        // 3. RESOLVE COLLEGE
        College college = collegeRepo.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(req.getCollegeName()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "College not found"));

        // 4. RESOLVE DRIVES
        List<CollegeDrive> activeCollegeDrives = collegeDriveRepo.findByCollege_Id(college.getId()).stream()
                .filter(cd -> cd.getDrive() != null)
                .filter(cd -> cd.getDrive().getDriveStatus() != null)
                .filter(cd -> cd.getDrive().getDriveStatus().getStatusName() != null)
                .filter(cd -> cd.getDrive().getDriveStatus().getStatusName().equalsIgnoreCase("SCHEDULED"))
                .toList();

        if (activeCollegeDrives.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No scheduled drives for this college");

        // 5. RESOLVE COURSE & STREAM
        Course course = courseRepo.findAll().stream()
                .filter(c -> c.getCourseName().equalsIgnoreCase(req.getCourseName()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course not found"));

        Stream stream = streamRepo.findAll().stream()
                .filter(s -> s.getStreamName().equalsIgnoreCase(req.getStreamName()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stream not found"));

        // 6. RESOLVE JOB (Tally check: ensure req method matches your DTO)
        Job job = jobRepo.findByJobRoleIgnoreCase(req.getJobName()) 
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job not found"));

        // 7. MATCH DRIVE JOB USING COLLEGE DRIVE + JOB + COURSE + STREAM
        DriveJob matchedDriveJob = null;
        for (CollegeDrive cd : activeCollegeDrives) {
            matchedDriveJob = driveJobRepo.findByDrive(cd.getDrive()).stream()
                    .filter(dj -> dj.getJob() != null)
                    .filter(dj -> dj.getJob().getId().equals(job.getId()))
                    .filter(dj -> dj.getBranch() != null)
                    .filter(dj -> dj.getBranch().getId().equals(course.getId()))
                    .filter(dj -> dj.getStream() != null)
                    .filter(dj -> dj.getStream().getId().equals(stream.getId()))
                    .findFirst()
                    .orElse(null);
            if (matchedDriveJob != null) break;
        }

        if (matchedDriveJob == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job not available for selected college, course and stream");

        // 7.5 VALIDATE DRIVEJOB ELIGIBILITY CRITERIA
        if (matchedDriveJob.getCgpaCutoff() == null
                || req.getCgpa() < matchedDriveJob.getCgpaCutoff())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CGPA below required cutoff");

        if (matchedDriveJob.getTenthCutOffPercentage() == null
                || req.getTenthPercent().compareTo(BigDecimal.valueOf(matchedDriveJob.getTenthCutOffPercentage())) < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "10th percentage below required cutoff");

        if (matchedDriveJob.getTwelfthCutOffPercentage() == null
                || req.getTwelfthPercent().compareTo(BigDecimal.valueOf(matchedDriveJob.getTwelfthCutOffPercentage())) < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "12th percentage below required cutoff");
        
        if (matchedDriveJob.getBacklogsEligibility() == null
                || req.getCurrentBacklogs() > matchedDriveJob.getBacklogsEligibility())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current backlogs exceed allowed limit");
        // 8. CREATE STUDENT
        Student student = new Student();
        student.setCollege(college);
        student.setCourse(course);
        student.setStream(stream);
        student.setFirstName(req.getFirstName());
        student.setLastName(req.getLastName());
        student.setFullName(req.getFirstName() + " " + req.getLastName());
        student.setGender(req.getGender().getValue());
        student.setCgpa(BigDecimal.valueOf(req.getCgpa()));
        student.setResumeLink(req.getResumeLink().toString());
        student.setEmail(req.getEmail());
        student.setPhoneNumber(req.getPhoneNumber());
        student.setRollNo(req.getRollNo());
        student.setBatch(req.getBatch());
        student.setDob(req.getDob());
        student.setTenthPercent(req.getTenthPercent().intValue());
        student.setTenthYearOfPassing(req.getTenthYearOfPassing());
        student.setTwelfthPercent(req.getTwelfthPercent().intValue());
        student.setTwelfthYearOfPassing(req.getTwelfthYearOfPassing());
        student.setCurrentBacklogs(req.getCurrentBacklogs());

        Status activeStatus = statusRepository.findByStatusName("Active")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Active status not found"));

        // Tally: Using ID because Student entity likely expects Integer
        student.setStatusId(activeStatus.getId()); 

        student = studentRepo.save(student);

        // 9. MAPPING & INTERVIEW
        StudentDriveJob mapping = new StudentDriveJob();
        mapping.setStudent(student);
        mapping.setDriveJob(matchedDriveJob);
        mapping = studentDriveJobRepo.save(mapping);

        TierTotalRound tierTotalRound = tierTotalRoundRepo.findByTier_Id(college.getTier().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Tier config missing"));

        TierRound firstTierRound = tierRoundRepo.findByTierTotalRound_IdAndRoundOrder(tierTotalRound.getId(), 1)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "First round missing"));

        InterviewStatus inProgressStatus = interviewStatusRepo.findByStatus("In progress")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Status missing"));

        // Save Interview
        Interview interview = new Interview();
        interview.setStudentDriveJob(mapping);
        interview.setCurrentRound(firstTierRound.getDetailedRound());
        interview.setInterviewStatus(inProgressStatus);
        interview.setTotalMarks(0);
        interview.setTotalPercentage(0);
        interviewRepo.save(interview);

        // Save First Round
        InterviewRounds firstRound = new InterviewRounds();
        firstRound.setStudentDriveJob(mapping);
        firstRound.setDetailedRound(firstTierRound.getDetailedRound());
        firstRound.setInterviewStatus(inProgressStatus);
        firstRound.setTechSkillsRecommendation("NA");
        interviewRoundsRepo.save(firstRound);
    }
}
