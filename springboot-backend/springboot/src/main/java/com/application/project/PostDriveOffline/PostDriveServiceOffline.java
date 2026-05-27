//creating an offline drive for recruiter
package com.application.project.PostDriveOffline;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.DriveJob.DriveJob;
import com.application.project.DriveJob.DriveJobRepository;
import com.application.project.DriveStatus.DriveStatus;
import com.application.project.DriveStatus.DriveStatusRepository;
import com.application.project.DriveType.DriveType;
import com.application.project.DriveType.DriveTypeRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.Job.Job;
import com.application.project.Job.JobRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.Course.Course;
import com.application.project.Course.CourseRepository;
import com.application.project.Stream.Stream;
import com.application.project.Stream.StreamRepository;
import com.application.project.college.College;
import com.application.project.college.CollegeRepository;
import com.application.project.collegedrive.CollegeDrive;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.Collegee;
import com.application.project.model.CreateOfflineDriveRequest;
import com.application.project.model.CreateOfflineDriveResponse;
import com.application.project.model.DriveJobb;
import com.application.project.model.PanelistRequirementByDay;
import com.application.project.model.PanelistRequirementView;

import jakarta.transaction.Transactional;

@Service
public class PostDriveServiceOffline {

    private final DriveRepository driveRepository;
    private final DriveTypeRepository driveTypeRepository;
    private final DriveStatusRepository driveStatusRepository;
    private final CollegeRepository collegeRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final JobRepository jobRepository;
    private final DriveJobRepository driveJobRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final DriveDayRepository driveDayRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final StreamRepository streamRepository;

    public PostDriveServiceOffline(
            DriveRepository driveRepository,
            DriveTypeRepository driveTypeRepository,
            DriveStatusRepository driveStatusRepository,
            CollegeRepository collegeRepository,
            CollegeDriveRepository collegeDriveRepository,
            JobRepository jobRepository,
            DriveJobRepository driveJobRepository,
            PanelistDriveRepository panelistDriveRepository,
            DriveDayRepository driveDayRepository,
            EmployeeRepository employeeRepository,
            CourseRepository courseRepository,
            StreamRepository streamRepository) {

        this.driveRepository = driveRepository;
        this.driveTypeRepository = driveTypeRepository;
        this.driveStatusRepository = driveStatusRepository;
        this.collegeRepository = collegeRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.jobRepository = jobRepository;
        this.driveJobRepository = driveJobRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.driveDayRepository = driveDayRepository;
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.streamRepository = streamRepository;
    }

    @Transactional
    public CreateOfflineDriveResponse createOfflineDrive(CreateOfflineDriveRequest request) {

       //auth check
        Integer employeeId = EmployeeContext.get();
        if (employeeId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee creator = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"recruiter".equalsIgnoreCase(
                creator.getEmployeeStatus().getDesignation())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only recruiters can create drives");
        }

      //fetch data
        DriveType offlineType = driveTypeRepository.findAll().stream()
                .filter(dt -> "OFFLINE".equalsIgnoreCase(dt.getMode()))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "OFFLINE drive type not found"));

        DriveStatus scheduledStatus = driveStatusRepository.findAll().stream()
                .filter(ds -> "SCHEDULED".equalsIgnoreCase(ds.getStatusName()))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "SCHEDULED status not found"));

        College college = collegeRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(
                        request.getCollege().getCollegeName()))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "College not found"));

       //validation before saving
        List<CollegeDrive> drivesOfCollege =
                collegeDriveRepository.findByCollege_Id(college.getId());

        boolean hasActiveDrive = drivesOfCollege.stream()
                .anyMatch(cd -> {
                    String status = cd.getDrive()
                            .getDriveStatus()
                            .getStatusName();
                    return status.equalsIgnoreCase("SCHEDULED")
                            || status.equalsIgnoreCase("IN_PROGRESS");
                });

        if (hasActiveDrive) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "College '" + college.getName() +
                            "' is already enrolled in an active drive."
            );
        }

     //validate jobs and tier
        Integer collegeTierNumber = college.getTier().getTierNumber();

        Set<String> branchJobPairs = new HashSet<>();

        for (DriveJobb jobReq : request.getJobs()) {

            Job job = jobRepository.findAll().stream()
                    .filter(j -> j.getJobRole()
                            .equalsIgnoreCase(jobReq.getJobTitle()))
                    .findFirst()
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Job not found: " + jobReq.getJobTitle()));

            for (String courseName : resolveCourseNames(jobReq)) {
                String pairKey = courseName.trim().toLowerCase() + "_" +
                        jobReq.getStreamName().trim().toLowerCase() + "_" +
                        job.getJobRole().trim().toLowerCase();

                if (branchJobPairs.contains(pairKey)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Duplicate course-stream-job pair found: Course '" +
                                    courseName + "', Stream '" + jobReq.getStreamName() +
                                    "' with Job '" + job.getJobRole() + "'"
                    );
                }

                branchJobPairs.add(pairKey);
            }

            Integer jobTierNumber = job.getTier().getTierNumber();

            if (!jobTierNumber.equals(collegeTierNumber)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Job tier does not match college tier");
            }
        }

        //create drive
        Drive drive = new Drive();
        drive.setStartDate(request.getStartDate());
        drive.setEndDate(request.getEndDate());
        drive.setDriveType(offlineType);
        drive.setDriveStatus(scheduledStatus);
        drive.setEmployeeCreatedBy(creator);
        drive.setTotalPanelistApply(0);

        drive = driveRepository.save(drive);

        //map clg
        CollegeDrive cd = new CollegeDrive();
        cd.setDrive(drive);
        cd.setCollege(college);
        collegeDriveRepository.save(cd);

       //save jobs
        for (DriveJobb jobReq : request.getJobs()) {

            Job job = jobRepository.findAll().stream()
                    .filter(j -> j.getJobRole()
                            .equalsIgnoreCase(jobReq.getJobTitle()))
                    .findFirst()
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Job not found: " + jobReq.getJobTitle()));

            Stream stream = resolveStream(jobReq.getStreamName());

            for (String courseName : resolveCourseNames(jobReq)) {
                DriveJob dj = new DriveJob();
                dj.setDrive(drive);
                dj.setJob(job);
                dj.setBranch(resolveBranch(courseName));
                dj.setStream(stream);
                dj.setPackageValue(jobReq.getPackage());
                dj.setTenthCutOffPercentage(jobReq.getMin10thPercent());
                dj.setTwelfthCutOffPercentage(jobReq.getMin12thPercent());
                dj.setCgpaCutoff(jobReq.getMinCgpa().intValue());
                dj.setBacklogsEligibility(jobReq.getMaxBacklogs());

                driveJobRepository.save(dj);
            }
        }

       //create drivedays
        Map<LocalDate, DriveDay> driveDayMap = new HashMap<>();

        LocalDate date = request.getStartDate();
        while (!date.isAfter(request.getEndDate())) {
            DriveDay dd = new DriveDay();
            dd.setDrive(drive);
            dd.setDates(date);
            driveDayMap.put(date, driveDayRepository.save(dd));
            date = date.plusDays(1);
        }

        //pannelist req
        Map<LocalDate, PanelistRequirementView> reqMap = new HashMap<>();

        for (PanelistRequirementByDay pr : request.getPanelistRequirement()) {

            LocalDate reqDate = pr.getDate();

            if (reqDate.isBefore(request.getStartDate())
                    || reqDate.isAfter(request.getEndDate())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Panelist requirement date outside drive range: " + reqDate);
            }

            reqMap.put(reqDate, pr.getPanelistRequirement());
        }

        PanelistRequirementView firstDayReq =
                reqMap.get(request.getStartDate());

        if (firstDayReq == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Panelist requirement for first day is mandatory");
        }

       //panelist drive
        int totalPanelists = 0;

        for (Map.Entry<LocalDate, DriveDay> entry : driveDayMap.entrySet()) {

            PanelistRequirementView pr =
                    reqMap.getOrDefault(entry.getKey(), firstDayReq);

            PanelistDrive pd = new PanelistDrive();
            pd.setDriveDay(entry.getValue());
            pd.setPanelistHR(pr.getHrRequired());
            pd.setPanelistTechnical(pr.getTechnicalRequired());
            pd.setPanelistG13(pr.getG13Required());

            totalPanelists +=
                    pr.getHrRequired()
                            + pr.getTechnicalRequired()
                            + pr.getG13Required();

            panelistDriveRepository.save(pd);
        }

        drive.setTotalPanelistApply(totalPanelists);
        driveRepository.save(drive);
        CreateOfflineDriveResponse response = new CreateOfflineDriveResponse();

        response.setId(drive.getId());
        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());
        Collegee collegeDto = new Collegee();

        
        collegeDto.setCollegeName(college.getName()); // adjust based on your fields
        collegeDto.setLocation(college.getLocation());

        response.setCollege(collegeDto);
        // quick mapping (OK for now)
        response.setJobs(request.getJobs());
        response.setPanelistRequirement(request.getPanelistRequirement());

        return response;
    }

    private Course resolveBranch(String branchName) {
        return courseRepository.findByCourseNameIgnoreCase(branchName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Branch not found: " + branchName));
    }

    private Stream resolveStream(String streamName) {
        return streamRepository.findByStreamNameIgnoreCase(streamName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Stream not found: " + streamName));
    }

    private List<String> resolveCourseNames(DriveJobb jobReq) {
        if (jobReq.getCourseNames() != null && !jobReq.getCourseNames().isEmpty()) {
            return jobReq.getCourseNames();
        }

        if (jobReq.getBranch() != null && !jobReq.getBranch().isBlank()) {
            List<String> courseNames = new ArrayList<>();
            courseNames.add(jobReq.getBranch());
            return courseNames;
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "At least one course is required");
    }
}
