//offline drive view for panelist
package com.application.project.PanelistOfflineView;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.DriveJob.DriveJob;
import com.application.project.DriveJob.DriveJobRepository;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.*;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PanelistOfflineDriveService {

    private final DriveRepository driveRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final DriveJobRepository driveJobRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final PanelistAvailabilityRepository availabilityRepository;
    private final DriveDayRepository driveDayRepository;

    public PanelistOfflineDriveService(
            DriveRepository driveRepository,
            CollegeDriveRepository collegeDriveRepository,
            DriveJobRepository driveJobRepository,
            PanelistDriveRepository panelistDriveRepository,
            PanelistAvailabilityRepository availabilityRepository,
            DriveDayRepository driveDayRepository) {

        this.driveRepository = driveRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.driveJobRepository = driveJobRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.availabilityRepository = availabilityRepository;
        this.driveDayRepository = driveDayRepository;
    }

    public PanelistOfflineDriveViewResponse getPanelistOfflineDriveView(Integer driveId) {

        Integer employeeId = EmployeeContext.get();
        if (employeeId == null) {
            throw new RuntimeException("Employee not logged in");
        }

        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (!"OFFLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {
            throw new RuntimeException("Not an offline drive");
        }

        PanelistOfflineDriveViewResponse response =
                new PanelistOfflineDriveViewResponse();

      

        DriveTypeoff type = new DriveTypeoff();
        type.setMode(drive.getDriveType().getMode());
        response.setDriveType(type);

        DriveStatuss status = new DriveStatuss();
        status.setStatusName(drive.getDriveStatus().getStatusName());
        response.setDriveStatus(status);

        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());

        //college

        collegeDriveRepository.findByDrive_Id(driveId)
                .stream()
                .findFirst()
                .ifPresent(cd -> {
                    Collegee c = new Collegee();
                    c.setCollegeName(cd.getCollege().getName());
                    c.setLocation(cd.getCollege().getLocation());
                    if (cd.getCollege().getTier() != null) {
                        c.setTier(String.valueOf(
                                cd.getCollege().getTier().getTierNumber()));
                    }
                    response.setCollege(c);
                });

        List<DriveJobb> jobs = driveJobRepository.findByDrive(drive)
                .stream()
                .map(dj -> {
                    DriveJobb j = new DriveJobb();
                    j.setJobTitle(dj.getJob().getJobRole());
                    j.setBranch(dj.getBranch() != null ? dj.getBranch().getCourseName() : null);
                    j.setStreamName(dj.getStream() != null ? dj.getStream().getStreamName() : null);
                    j.setPackage(dj.getPackageValue());
                    j.setMin10thPercent(dj.getTenthCutOffPercentage());
                    j.setMin12thPercent(dj.getTwelfthCutOffPercentage());
                    j.setMinCgpa(dj.getCgpaCutoff().floatValue());
                    j.setMaxBacklogs(dj.getBacklogsEligibility());
                    return j;
                })
                .toList();

        response.setJobs(jobs);

 
        List<PanelistRequirementByDay> requirementList = new ArrayList<>();

        for (PanelistDrive pd : panelistDriveRepository.findAll()) {

            if (!pd.getDriveDay().getDrive().getId().equals(driveId)) {
                continue;
            }

            DriveDay driveDay = pd.getDriveDay();

            PanelistRequirementView view = new PanelistRequirementView();
            view.setHrRequired(pd.getPanelistHR());
            view.setTechnicalRequired(pd.getPanelistTechnical());
            view.setG13Required(pd.getPanelistG13());

            // per DriveDay + per Role
            view.setHrApplied((int)
                    availabilityRepository
                            .countByDriveDayAndEmployee_PannelistType(
                                    driveDay, "HR"));

            view.setTechnicalApplied((int)
                    availabilityRepository
                            .countByDriveDayAndEmployee_PannelistType(
                                    driveDay, "TECHNICAL"));

            view.setG13Applied((int)
                    availabilityRepository
                            .countByDriveDayAndEmployee_PannelistType(
                                    driveDay, "G13"));

            PanelistRequirementByDay byDay = new PanelistRequirementByDay();
            byDay.setDate(driveDay.getDates());
            byDay.setPanelistRequirement(view);

            requirementList.add(byDay);
        }

        response.setPanelistRequirement(requirementList);
    
        List<DriveDayy> driveDays = new ArrayList<>();

        for (DriveDay dd : driveDayRepository.findByDrive(drive)) {
            DriveDayy d = new DriveDayy();
            d.setDriveDate(dd.getDates());
            driveDays.add(d);
        }

        response.setDriveDays(driveDays);

      //already applied

     // Already Applied
        boolean alreadyApplied = availabilityRepository
                .existsByEmployee_IdAndDriveDay_Drive_Id(employeeId, driveId);
        response.setAlreadyApplied(alreadyApplied);

        // ── appliedDates ───────────────────────────────────────────────────────
        if (alreadyApplied) {
            List<LocalDate> appliedDates = availabilityRepository
                    .findByEmployee_IdAndDriveDay_Drive_Id(employeeId, driveId)
                    .stream()
                    .map(pa -> pa.getDriveDay().getDates())
                    .distinct()
                    .sorted()
                    .toList();

            response.setAppliedDates(appliedDates);
        }
       
        return response;
    }
}
