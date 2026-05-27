//online drive view for panelist 
package com.application.project.PanelistOnlineView;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveJob.DriveJob;
import com.application.project.DriveJob.DriveJobRepository;
import com.application.project.collegedrive.CollegeDrive;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.SlotDriveDay.SlotDriveDay;
import com.application.project.SlotDriveDay.SlotDriveDayRepository;
import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.*;
import com.application.project.college.College;
import com.application.project.tier.Tier;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PanelistOnlineDriveService {

    private final DriveRepository driveRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final DriveJobRepository driveJobRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final DriveDayRepository driveDayRepository;
    private final SlotDriveDayRepository slotDriveDayRepository;
    private final OnlineSlotRepository onlineSlotRepository;

    public PanelistOnlineDriveService(
            DriveRepository driveRepository,
            CollegeDriveRepository collegeDriveRepository,
            DriveJobRepository driveJobRepository,
            PanelistDriveRepository panelistDriveRepository,
            DriveDayRepository driveDayRepository,
            SlotDriveDayRepository slotDriveDayRepository,
            OnlineSlotRepository onlineSlotRepository
    ) {
        this.driveRepository = driveRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.driveJobRepository = driveJobRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.driveDayRepository = driveDayRepository;
        this.slotDriveDayRepository = slotDriveDayRepository;
        this.onlineSlotRepository = onlineSlotRepository;
    }

    public PanelistOnlineDriveViewResponse getPanelistOnlineDriveView(Integer driveId) {

        Integer employeeId = EmployeeContext.get();
        if (employeeId == null) {
            throw new RuntimeException("Employee not logged in");
        }

        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (!"ONLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {
            throw new RuntimeException("Not an online drive");
        }

        PanelistOnlineDriveViewResponse response =
                new PanelistOnlineDriveViewResponse();

    

        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());

        DriveTypeon type = new DriveTypeon();
        type.setMode(drive.getDriveType().getMode());
        response.setDriveType(type);

        DriveStatuss status = new DriveStatuss();
        status.setStatusName(drive.getDriveStatus().getStatusName());
        response.setDriveStatus(status);

   

        List<Collegee> colleges = new ArrayList<>();
        for (CollegeDrive cd : collegeDriveRepository.findByDrive_Id(driveId)) {
            College c = cd.getCollege();
            Collegee ce = new Collegee();
            ce.setCollegeName(c.getName());
            ce.setLocation(c.getLocation());
            Tier tier = c.getTier();
            ce.setTier(tier != null ? String.valueOf(tier.getTierNumber()) : null);
            colleges.add(ce);
        }
        response.setColleges(colleges);


        List<DriveJobb> jobs = new ArrayList<>();
        for (DriveJob dj : driveJobRepository.findByDrive(drive)) {
            DriveJobb j = new DriveJobb();
            j.setJobTitle(dj.getJob().getJobRole());
            j.setBranch(dj.getBranch() != null ? dj.getBranch().getCourseName() : null);
            j.setStreamName(dj.getStream() != null ? dj.getStream().getStreamName() : null);
            j.setPackage(dj.getPackageValue());
            j.setMin10thPercent(dj.getTenthCutOffPercentage());
            j.setMin12thPercent(dj.getTwelfthCutOffPercentage());
            j.setMinCgpa(dj.getCgpaCutoff() != null
                    ? dj.getCgpaCutoff().floatValue()
                    : null);
            j.setMaxBacklogs(dj.getBacklogsEligibility());
            jobs.add(j);
        }
        response.setJobs(jobs);

    

        List<PanelistRequirementByDay> requirementList = new ArrayList<>();

        for (PanelistDrive pd : panelistDriveRepository.findAll()) {

            if (!pd.getDriveDay().getDrive().getId().equals(driveId)) {
                continue;
            }

            DriveDay driveDay = pd.getDriveDay();

            // DISTINCT employee sets per role
            Set<Integer> hrEmployees = new HashSet<>();
            Set<Integer> techEmployees = new HashSet<>();
            Set<Integer> g13Employees = new HashSet<>();

            // SlotDriveDays for this DriveDay
            List<Integer> slotDriveDayIds = new ArrayList<>();
            for (SlotDriveDay sdd : slotDriveDayRepository.findAll()) {
                if (sdd.getDriveDay().getId().equals(driveDay.getId())) {
                    slotDriveDayIds.add(sdd.getId());
                }
            }

            // Count DISTINCT employees per role
            for (OnlineSlot os : onlineSlotRepository.findAll()) {

                if (!slotDriveDayIds.contains(os.getSlotDriveDay().getId())) {
                    continue;
                }

                Integer empId = os.getEmployee().getId();
                String role = os.getEmployee().getPannelistType();

                if ("HR".equalsIgnoreCase(role)) {
                    hrEmployees.add(empId);
                } else if ("TECHNICAL".equalsIgnoreCase(role)) {
                    techEmployees.add(empId);
                } else if ("G13".equalsIgnoreCase(role)) {
                    g13Employees.add(empId);
                }
            }

            PanelistRequirementView view = new PanelistRequirementView();
            view.setHrRequired(pd.getPanelistHR());
            view.setTechnicalRequired(pd.getPanelistTechnical());
            view.setG13Required(pd.getPanelistG13());
            view.setHrApplied(hrEmployees.size());
            view.setTechnicalApplied(techEmployees.size());
            view.setG13Applied(g13Employees.size());

            PanelistRequirementByDay byDay = new PanelistRequirementByDay();
            byDay.setDate(driveDay.getDates());
            byDay.setPanelistRequirement(view);

            requirementList.add(byDay);
        }

        response.setPanelistRequirement(requirementList);

  

        List<DriveDaySlott> driveDaySlots = new ArrayList<>();

        for (DriveDay dd : driveDayRepository.findByDrive(drive)) {

            DriveDayy day = new DriveDayy();
            day.setDriveDate(dd.getDates());

            List<Slott> slots = new ArrayList<>();
            for (SlotDriveDay sdd : slotDriveDayRepository.findAll()) {
                if (!sdd.getDriveDay().getId().equals(dd.getId())) continue;

                Slott s = new Slott();
                s.setStartTime(sdd.getSlot().getStartTime().toString());
                s.setEndTime(sdd.getSlot().getEndTime().toString());
                slots.add(s);
            }

            if (!slots.isEmpty()) {
                DriveDaySlott dds = new DriveDaySlott();
                dds.setDriveDay(day);
                dds.setSlots(slots);
                driveDaySlots.add(dds);
            }
        }

        response.setDriveDays(driveDaySlots);

      

     // Already Applied — use repository method instead of findAll() loop
        boolean alreadyApplied = onlineSlotRepository
                .existsByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(employeeId, driveId);
        response.setAlreadyApplied(alreadyApplied);

        // ── appliedSlots ───────────────────────────────────────────────────────
        if (alreadyApplied) {
            List<AppliedSlot> appliedSlots = onlineSlotRepository
                    .findByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(employeeId, driveId)
                    .stream()
                    .map(os -> {
                        AppliedSlot as = new AppliedSlot();
                        as.setDate(os.getSlotDriveDay().getDriveDay().getDates());
                        as.setStartTime(os.getSlotDriveDay().getSlot().getStartTime().toString());
                        as.setEndTime(os.getSlotDriveDay().getSlot().getEndTime().toString());
                        return as;
                    })
                    .toList();

            response.setAppliedSlots(appliedSlots);
        }
    
        return response;
    }
}
