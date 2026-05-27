//updating an online drive by recruiter
package com.application.project.PutDriveOnline;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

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
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.Job.Job;
import com.application.project.Job.JobRepository;
import com.application.project.Course.Course;
import com.application.project.Course.CourseRepository;
import com.application.project.Stream.Stream;
import com.application.project.Stream.StreamRepository;
import com.application.project.college.College;
import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.SlotDriveDay.SlotDriveDay;
import com.application.project.SlotDriveDay.SlotDriveDayRepository;
import com.application.project.collegedrive.CollegeDrive;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.Collegee;
import com.application.project.model.CreateOnlineDriveResponse;
import com.application.project.model.DriveDaySlott;
import com.application.project.model.DriveJobb;
import com.application.project.model.PanelistRequirementByDay;
import com.application.project.model.PanelistRequirementView;
import com.application.project.model.Slott;
import com.application.project.model.UpdateOnlineDriveRequest;
import com.application.project.slot.Slot;
import com.application.project.slot.SlotRepository;

import jakarta.transaction.Transactional;

@Service
public class PutDriveOnlineService {

    private final DriveRepository driveRepository;
    private final DriveDayRepository driveDayRepository;
    private final DriveJobRepository driveJobRepository;
    private final JobRepository jobRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final SlotDriveDayRepository slotDriveDayRepository;
    private final OnlineSlotRepository onlineSlotRepository;
    private final EmployeeRepository employeeRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final SlotRepository slotRepository;
    private final DriveStatusRepository driveStatusRepository;
    private final CourseRepository courseRepository;
    private final StreamRepository streamRepository;

    public PutDriveOnlineService(
            DriveRepository driveRepository,
            DriveDayRepository driveDayRepository,
            DriveJobRepository driveJobRepository,
            JobRepository jobRepository,
            PanelistDriveRepository panelistDriveRepository,
            SlotDriveDayRepository slotDriveDayRepository,
            OnlineSlotRepository onlineSlotRepository,
            EmployeeRepository employeeRepository,
            CollegeDriveRepository collegeDriveRepository,
            SlotRepository slotRepository,
            DriveStatusRepository driveStatusRepository,
            CourseRepository courseRepository,
            StreamRepository streamRepository
    ) {
        this.driveRepository = driveRepository;
        this.driveDayRepository = driveDayRepository;
        this.driveJobRepository = driveJobRepository;
        this.jobRepository = jobRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.slotDriveDayRepository = slotDriveDayRepository;
        this.onlineSlotRepository = onlineSlotRepository;
        this.employeeRepository = employeeRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.slotRepository=slotRepository;
        this.driveStatusRepository = driveStatusRepository;  ;
        this.courseRepository = courseRepository;
        this.streamRepository = streamRepository;
    }

    @Transactional
    public CreateOnlineDriveResponse  updateOnlineDrive(Integer driveId, UpdateOnlineDriveRequest request) {

        // auth
        Integer empId = EmployeeContext.get();
        if (empId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee updater = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (updater.getEmployeeStatus() == null ||
                !"recruiter".equalsIgnoreCase(updater.getEmployeeStatus().getDesignation())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters can update drives");
        }

        // drive
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Drive not found"));

        if (!"ONLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not an online drive");
        }

        // status
        if (request.getDriveStatus() != null) {
            DriveStatus status = driveStatusRepository
                    .findByStatusNameIgnoreCase(request.getDriveStatus().getValue())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status"));
            drive.setDriveStatus(status);
        }

        drive.setStartDate(request.getStartDate());
        drive.setEndDate(request.getEndDate());

        // drive day
        List<DriveDay> existingDays = driveDayRepository.findByDrive(drive);

        List<LocalDate> newDates =
                request.getStartDate()
                        .datesUntil(request.getEndDate().plusDays(1))
                        .toList();

        List<SlotDriveDay> allSlotDriveDays = slotDriveDayRepository.findAll();
        List<OnlineSlot> allOnlineSlots = onlineSlotRepository.findAll();

        // delete older days
        for (DriveDay dd : existingDays) {

            if (!newDates.contains(dd.getDates())) {

                // 1. delete panelists
                List<PanelistDrive> panelists =
                        panelistDriveRepository.findAll()
                                .stream()
                                .filter(pd -> pd.getDriveDay().getId().equals(dd.getId()))
                                .toList();

                panelistDriveRepository.deleteAll(panelists);

                // 2.delete slots
                for (SlotDriveDay sdd : allSlotDriveDays) {

                    if (sdd.getDriveDay().getId().equals(dd.getId())) {

                        for (OnlineSlot os : allOnlineSlots) {
                            if (os.getSlotDriveDay().getId().equals(sdd.getId())) {
                                onlineSlotRepository.delete(os);
                            }
                        }

                        slotDriveDayRepository.delete(sdd);
                    }
                }

                // 3. delete drive day
                driveDayRepository.delete(dd);
            }
        }

        // add new days
        for (LocalDate d : newDates) {

            boolean exists = existingDays.stream()
                    .anyMatch(x -> x.getDates().equals(d));

            if (!exists) {
                DriveDay newDay = new DriveDay();
                newDay.setDrive(drive);
                newDay.setDates(d);
                driveDayRepository.save(newDay);
            }
        }

        //panelist
        int totalPanelists = 0;

        for (PanelistRequirementByDay req : request.getPanelistRequirement()) {

            DriveDay driveDay = driveDayRepository.findByDrive(drive)
                    .stream()
                    .filter(dd -> dd.getDates().equals(req.getDate()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date"));
            PanelistDrive panelist = panelistDriveRepository.findAll()
                    .stream()
                    .filter(p -> p.getDriveDay().getId().equals(driveDay.getId()))
                    .findFirst()
                    .orElse(null);

            
            if (panelist == null) {
                panelist = new PanelistDrive();
                panelist.setDriveDay(driveDay);
            }
            PanelistRequirementView pr = req.getPanelistRequirement();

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
        driveJobRepository.deleteAll(driveJobRepository.findByDrive(drive));

        for (DriveJobb jobReq : request.getJobs()) {

            Job job = jobRepository.findByJobRoleIgnoreCase(jobReq.getJobTitle())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid job"));

            List<CollegeDrive> cds = collegeDriveRepository.findByDrive_Id(drive.getId());

            Integer tier = cds.get(0).getCollege().getTier().getTierNumber();

            for (CollegeDrive cd : cds) {
                if (!cd.getCollege().getTier().getTierNumber().equals(tier)) {
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Tier mismatch");
                }
            }

            if (!job.getTier().getTierNumber().equals(tier)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job tier mismatch");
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

        // slots
        for (DriveDaySlott daySlot : request.getSlots()) {

            LocalDate date = daySlot.getDriveDay().getDriveDate();

            DriveDay driveDay = driveDayRepository.findByDrive(drive)
                    .stream()
                    .filter(dd -> dd.getDates().equals(date))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid slot day"));

            List<SlotDriveDay> existing = slotDriveDayRepository.findByDriveDay_Id(driveDay.getId());

            for (SlotDriveDay s : existing) {

                List<OnlineSlot> applied =
                        onlineSlotRepository.findBySlotDriveDay_Id(s.getId());

                onlineSlotRepository.deleteAll(applied);
                slotDriveDayRepository.delete(s);
            }

            for (Slott slotReq : daySlot.getSlots()) {

                LocalTime start = LocalTime.parse(slotReq.getStartTime());
                LocalTime end = LocalTime.parse(slotReq.getEndTime());

                Slot slot = slotRepository
                        .findByStartTimeAndEndTime(start, end)
                        .orElseGet(() -> {
                            Slot s = new Slot();
                            s.setStartTime(start);
                            s.setEndTime(end);
                            return slotRepository.save(s);
                        });

                SlotDriveDay map = new SlotDriveDay();
                map.setDriveDay(driveDay);
                map.setSlot(slot);

                slotDriveDayRepository.save(map);
            }
        }

        driveRepository.save(drive);
        CreateOnlineDriveResponse response = new CreateOnlineDriveResponse();

        response.setId(drive.getId());
        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());

        // map colleges
        List<CollegeDrive> cds = collegeDriveRepository.findByDrive_Id(drive.getId());

        List<Collegee> collegeDtos = new ArrayList<>();
        for (CollegeDrive cd : cds) {
            College c = cd.getCollege();

            Collegee dto = new Collegee();
            dto.setCollegeName(c.getName());
            dto.setLocation(c.getLocation());

            collegeDtos.add(dto);
        }
        response.setCollegeName(collegeDtos);

        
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
}
