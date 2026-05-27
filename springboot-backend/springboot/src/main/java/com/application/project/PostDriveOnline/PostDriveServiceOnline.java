//creating an online drive for recruiter
package com.application.project.PostDriveOnline;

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

import com.application.project.slot.Slot;
import com.application.project.slot.SlotRepository;

import com.application.project.SlotDriveDay.SlotDriveDay;
import com.application.project.SlotDriveDay.SlotDriveDayRepository;

import com.application.project.context.EmployeeContext;
import com.application.project.model.Collegee;
import com.application.project.model.CreateOnlineDriveRequest;
import com.application.project.model.CreateOnlineDriveResponse;
import com.application.project.model.DriveDaySlott;
import com.application.project.model.DriveJobb;
import com.application.project.model.PanelistRequirementByDay;
import com.application.project.model.PanelistRequirementView;
import com.application.project.model.Slott;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class PostDriveServiceOnline {

    private final DriveRepository driveRepository;
    private final DriveTypeRepository driveTypeRepository;
    private final DriveStatusRepository driveStatusRepository;
    private final CollegeRepository collegeRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final JobRepository jobRepository;
    private final DriveJobRepository driveJobRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final DriveDayRepository driveDayRepository;
    private final SlotRepository slotRepository;
    private final SlotDriveDayRepository slotDriveDayRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;
    private final StreamRepository streamRepository;

    public PostDriveServiceOnline(
            DriveRepository driveRepository,
            DriveTypeRepository driveTypeRepository,
            DriveStatusRepository driveStatusRepository,
            CollegeRepository collegeRepository,
            CollegeDriveRepository collegeDriveRepository,
            JobRepository jobRepository,
            DriveJobRepository driveJobRepository,
            PanelistDriveRepository panelistDriveRepository,
            DriveDayRepository driveDayRepository,
            SlotRepository slotRepository,
            SlotDriveDayRepository slotDriveDayRepository,
            EmployeeRepository employeeRepository,
            CourseRepository courseRepository,
            StreamRepository streamRepository
    ) {
        this.driveRepository = driveRepository;
        this.driveTypeRepository = driveTypeRepository;
        this.driveStatusRepository = driveStatusRepository;
        this.collegeRepository = collegeRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.jobRepository = jobRepository;
        this.driveJobRepository = driveJobRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.driveDayRepository = driveDayRepository;
        this.slotRepository = slotRepository;
        this.slotDriveDayRepository = slotDriveDayRepository;
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
        this.streamRepository = streamRepository;
    }

    @Transactional
    public CreateOnlineDriveResponse createOnlineDrive(CreateOnlineDriveRequest request) {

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
                    HttpStatus.FORBIDDEN,
                    "Only recruiters can create online drives");
        }

        DriveType onlineType = driveTypeRepository.findAll().stream()
                .filter(dt -> "ONLINE".equalsIgnoreCase(dt.getMode()))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "ONLINE drive type not found"));

        DriveStatus scheduledStatus = driveStatusRepository.findAll().stream()
                .filter(ds -> "SCHEDULED".equalsIgnoreCase(ds.getStatusName()))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "SCHEDULED status not found"));

        Integer expectedTier = null;
        List<College> colleges = new ArrayList<>();

        for (var collegeReq : request.getCollegeName()) {

            String collegeName = collegeReq.getCollegeName();

            College college = collegeRepository.findAll().stream()
                    .filter(c -> c.getName().equalsIgnoreCase(collegeName))
                    .findFirst()
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "College not found: " + collegeName));

            Integer collegeId = college.getId();

            List<CollegeDrive> drivesOfCollege =
                    collegeDriveRepository.findByCollege_Id(collegeId);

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
                        "College already enrolled in an active drive: " + collegeId +
                                ". Wait until it is Completed or Cancelled."
                );
            }

            Integer tier = college.getTier().getTierNumber();

            if (expectedTier == null) {
                expectedTier = tier;
            } else if (!expectedTier.equals(tier)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "All colleges must belong to same tier");
            }

            colleges.add(college);
        }

        Drive drive = new Drive();
        drive.setStartDate(request.getStartDate());
        drive.setEndDate(request.getEndDate());
        drive.setDriveType(onlineType);
        drive.setDriveStatus(scheduledStatus);
        drive.setEmployeeCreatedBy(creator);
        drive.setTotalPanelistApply(0);

        drive = driveRepository.save(drive);

        for (College college : colleges) {
            CollegeDrive cd = new CollegeDrive();
            cd.setDrive(drive);
            cd.setCollege(college);
            collegeDriveRepository.save(cd);
        }

        if (expectedTier == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one college must be selected");
        }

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

            Integer jobTier = job.getTier().getTierNumber();

            if (!jobTier.equals(expectedTier)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Job '" + job.getJobRole() +
                                "' belongs to Tier " + jobTier +
                                " but selected colleges belong to Tier " + expectedTier);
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

        Map<LocalDate, DriveDay> driveDayMap = new HashMap<>();

        LocalDate date = request.getStartDate();
        while (!date.isAfter(request.getEndDate())) {
            DriveDay dd = new DriveDay();
            dd.setDrive(drive);
            dd.setDates(date);
            driveDayMap.put(date, driveDayRepository.save(dd));
            date = date.plusDays(1);
        }

        Map<LocalDate, PanelistRequirementView> reqMap = new HashMap<>();

        for (PanelistRequirementByDay req : request.getPanelistRequirement()) {

            if (!driveDayMap.containsKey(req.getDate())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid panelist requirement date: " + req.getDate());
            }

            reqMap.put(req.getDate(), req.getPanelistRequirement());
        }

        PanelistRequirementView firstDayReq =
                reqMap.get(request.getStartDate());

        if (firstDayReq == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Panelist requirement for first day is mandatory");
        }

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

        Map<LocalDate, List<Slott>> slotMap = new HashMap<>();

        for (DriveDaySlott dds : request.getSlots()) {
            slotMap.put(dds.getDriveDay().getDriveDate(), dds.getSlots());
        }

        for (Map.Entry<LocalDate, List<Slott>> entry : slotMap.entrySet()) {

            DriveDay driveDay = driveDayMap.get(entry.getKey());
            if (driveDay == null) continue;

            validateNoSlotOverlap(entry.getValue());

            for (Slott slottReq : entry.getValue()) {

                LocalTime start = LocalTime.parse(slottReq.getStartTime());
                LocalTime end = LocalTime.parse(slottReq.getEndTime());

                Slot slot = slotRepository
                        .findByStartTimeAndEndTime(start, end)
                        .orElseGet(() -> {
                            Slot newSlot = new Slot();
                            newSlot.setStartTime(start);
                            newSlot.setEndTime(end);
                            return slotRepository.save(newSlot);
                        });

                boolean exists = slotDriveDayRepository
                        .existsByDriveDay_IdAndSlot_Id(driveDay.getId(), slot.getId());

                if (!exists) {
                    SlotDriveDay sdd = new SlotDriveDay();
                    sdd.setDriveDay(driveDay);
                    sdd.setSlot(slot);
                    slotDriveDayRepository.save(sdd);
                }
            }
        }
     // response body
        CreateOnlineDriveResponse response = new CreateOnlineDriveResponse();

        response.setId(drive.getId());
        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());

        // map colleges
        List<Collegee> collegeDtos = new ArrayList<>();
        for (College c : colleges) {
            Collegee dto = new Collegee();
            dto.setCollegeName(c.getName());
            dto.setLocation(c.getLocation());
            collegeDtos.add(dto);
        }
        response.setCollegeName(collegeDtos);

        // quick mapping
        response.setJobs(request.getJobs());
        response.setSlots(request.getSlots());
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

    private void validateNoSlotOverlap(List<Slott> slots) {

        for (int i = 0; i < slots.size(); i++) {

            LocalTime start1 = LocalTime.parse(slots.get(i).getStartTime());
            LocalTime end1 = LocalTime.parse(slots.get(i).getEndTime());

            for (int j = i + 1; j < slots.size(); j++) {

                LocalTime start2 = LocalTime.parse(slots.get(j).getStartTime());
                LocalTime end2 = LocalTime.parse(slots.get(j).getEndTime());

                if (start1.isBefore(end2) && start2.isBefore(end1)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Slot overlap detected on same day");
                }
            }
        }
    }
}
