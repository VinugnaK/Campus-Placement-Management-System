//updating an offline drive by recruiter
package com.application.project.PutDriveOffline;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.collegedrive.CollegeDrive;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.DriveJob.DriveJob;
import com.application.project.DriveJob.DriveJobRepository;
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
import com.application.project.context.EmployeeContext;
import com.application.project.college.College;  
import com.application.project.model.Collegee;
import com.application.project.model.CreateOfflineDriveResponse;
import com.application.project.model.DriveJobb;
import com.application.project.model.PanelistRequirementByDay;
import com.application.project.model.PanelistRequirementView;
import com.application.project.model.UpdateOfflineDriveRequest;
import com.application.project.DriveStatus.DriveStatus;
import com.application.project.DriveStatus.DriveStatusRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UpdateDriveServiceOffline {

    private final DriveRepository driveRepository;
    private final DriveJobRepository driveJobRepository;
    private final DriveDayRepository driveDayRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final JobRepository jobRepository;
    private final EmployeeRepository employeeRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final DriveStatusRepository driveStatusRepository;
    private final CourseRepository courseRepository;
    private final StreamRepository streamRepository;
    

    public UpdateDriveServiceOffline(
            DriveRepository driveRepository,
            DriveJobRepository driveJobRepository,
            DriveDayRepository driveDayRepository,
            PanelistDriveRepository panelistDriveRepository,
            JobRepository jobRepository,
            EmployeeRepository employeeRepository,
            CollegeDriveRepository collegeDriveRepository,
            DriveStatusRepository driveStatusRepository,
            CourseRepository courseRepository,
            StreamRepository streamRepository
    ) {
        this.driveRepository = driveRepository;
        this.driveJobRepository = driveJobRepository;
        this.driveDayRepository = driveDayRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.jobRepository = jobRepository;
        this.employeeRepository = employeeRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.driveStatusRepository = driveStatusRepository;
        this.courseRepository = courseRepository;
        this.streamRepository = streamRepository;
    }

    @Transactional
    public CreateOfflineDriveResponse  updateOfflineDrive(Integer driveId, UpdateOfflineDriveRequest request) {

        // AUTH 
        Integer employeeId = EmployeeContext.get();
        if (employeeId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee updater = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"recruiter".equalsIgnoreCase(updater.getEmployeeStatus().getDesignation())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters can update offline drives");
        }

        // drive
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Drive not found"));

        if (!"OFFLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This is not an offline drive");
        }

        // STATUS
        if (request.getDriveStatus() != null) {
            String statusFromRequest = request.getDriveStatus().getValue();

            DriveStatus status = driveStatusRepository.findAll()
                    .stream()
                    .filter(s -> s.getStatusName().equalsIgnoreCase(statusFromRequest))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid drive status: " + statusFromRequest));

            drive.setDriveStatus(status);
        }

        // DATES
        drive.setStartDate(request.getStartDate());
        drive.setEndDate(request.getEndDate());

        // drive day d
        List<DriveDay> existingDays = driveDayRepository.findByDrive(drive);

        List<LocalDate> newDates = request.getStartDate()
                .datesUntil(request.getEndDate().plusDays(1))
                .toList();

        // delete removed days
        for (DriveDay dd : existingDays) {
            if (!newDates.contains(dd.getDates())) {

                List<PanelistDrive> panelists =
                        panelistDriveRepository.findAll()
                                .stream()
                                .filter(pd -> pd.getDriveDay().getId().equals(dd.getId()))
                                .toList();

                panelistDriveRepository.deleteAll(panelists);
                driveDayRepository.delete(dd);
            }
        }

        // ADD new days
        for (LocalDate date : newDates) {

            boolean exists = existingDays.stream()
                    .anyMatch(dd -> dd.getDates().equals(date));

            if (!exists) {

                DriveDay newDay = new DriveDay();
                newDay.setDrive(drive);
                newDay.setDates(date);
                driveDayRepository.save(newDay);

                PanelistDrive pd = new PanelistDrive();
                pd.setDriveDay(newDay);
                pd.setPanelistHR(0);
                pd.setPanelistTechnical(0);
                pd.setPanelistG13(0);

                panelistDriveRepository.save(pd);
            }
        }

        // default panelist logic
        int totalPanelists = 0;

        Map<LocalDate, PanelistRequirementView> reqMap =
                new HashMap<LocalDate, PanelistRequirementView>();

        for (PanelistRequirementByDay req : request.getPanelistRequirement()) {

            LocalDate reqDate = req.getDate();

            if (reqDate.isBefore(request.getStartDate()) ||
                reqDate.isAfter(request.getEndDate())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Panelist requirement date outside drive range: " + reqDate
                );
            }

            reqMap.put(reqDate, req.getPanelistRequirement());
        }

        PanelistRequirementView defaultReq = request.getPanelistRequirement()
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "At least one panelist requirement required"))
                .getPanelistRequirement();

        List<DriveDay> allDays = driveDayRepository.findByDrive(drive);

        for (DriveDay driveDay : allDays) {

            LocalDate date = driveDay.getDates();

            PanelistRequirementView pr = reqMap.getOrDefault(date, defaultReq);

            PanelistDrive panelist = panelistDriveRepository.findAll()
                    .stream()
                    .filter(pd -> pd.getDriveDay().getId().equals(driveDay.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        PanelistDrive newPd = new PanelistDrive();
                        newPd.setDriveDay(driveDay);
                        return newPd;
                    });

            panelist.setPanelistHR(pr.getHrRequired());
            panelist.setPanelistTechnical(pr.getTechnicalRequired());
            panelist.setPanelistG13(pr.getG13Required());

            totalPanelists += pr.getHrRequired()
                    + pr.getTechnicalRequired()
                    + pr.getG13Required();

            panelistDriveRepository.save(panelist);
        }

        drive.setTotalPanelistApply(totalPanelists);

        // jobs
        List<DriveJob> existingJobs = driveJobRepository.findByDrive(drive);
        driveJobRepository.deleteAll(existingJobs);

        for (DriveJobb jobReq : request.getJobs()) {

            Job job = jobRepository.findAll()
                    .stream()
                    .filter(j -> j.getJobRole().equalsIgnoreCase(jobReq.getJobTitle()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Job not found: " + jobReq.getJobTitle()
                    ));

            List<CollegeDrive> collegeDrives =
                    collegeDriveRepository.findByDrive_Id(drive.getId());

            Integer jobTier = job.getTier().getTierNumber();

            for (CollegeDrive cd : collegeDrives) {
                Integer collegeTier = cd.getCollege().getTier().getTierNumber();

                if (!collegeTier.equals(jobTier)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Job tier " + jobTier +
                                    " does not match college tier " + collegeTier
                    );
                }
            }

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

        // SAVE
        driveRepository.save(drive);
        CreateOfflineDriveResponse response = new CreateOfflineDriveResponse();

        response.setId(drive.getId());
        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());

        //  college mapping
        List<CollegeDrive> cds = collegeDriveRepository.findByDrive_Id(drive.getId());

        if (!cds.isEmpty()) {
            College college = cds.get(0).getCollege();

            Collegee collegeDto = new Collegee();
            collegeDto.setCollegeName(college.getName());
            collegeDto.setLocation(college.getLocation());

            response.setCollege(collegeDto);
        }

        // jobs 
        response.setJobs(request.getJobs());

        // panelist requirement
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
