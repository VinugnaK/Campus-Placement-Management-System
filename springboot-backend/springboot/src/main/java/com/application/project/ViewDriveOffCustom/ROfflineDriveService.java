//view drive for offline for recruiter
package com.application.project.ViewDriveOffCustom;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.DriveJob.DriveJob;
import com.application.project.DriveJob.DriveJobRepository;
import com.application.project.collegedrive.CollegeDrive;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.college.College;
import com.application.project.model.*;
import com.application.project.tier.Tier;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.PanelistAvailability.PanelistAvailability;
import com.application.project.PanelistAvailability.PanelistAvailabilityRepository;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ROfflineDriveService {

    private final DriveRepository driveRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final DriveJobRepository driveJobRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final PanelistAvailabilityRepository panelistAvailabilityRepository;
    private final DriveDayRepository driveDayRepository;

    public ROfflineDriveService(
            DriveRepository driveRepository,
            CollegeDriveRepository collegeDriveRepository,
            DriveJobRepository driveJobRepository,
            PanelistDriveRepository panelistDriveRepository,
            PanelistAvailabilityRepository panelistAvailabilityRepository,
            DriveDayRepository driveDayRepository
    ) {
        this.driveRepository = driveRepository;
        this.collegeDriveRepository = collegeDriveRepository;
        this.driveJobRepository = driveJobRepository;
        this.panelistDriveRepository = panelistDriveRepository;
        this.panelistAvailabilityRepository = panelistAvailabilityRepository;
        this.driveDayRepository = driveDayRepository;
    }

    public OfflineDriveViewResponse getOfflineDriveView(Integer driveId) {

        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (!"OFFLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {
            throw new RuntimeException("Not an offline drive");
        }

        OfflineDriveViewResponse response = new OfflineDriveViewResponse();

        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());

        DriveTypeoff type = new DriveTypeoff();
        type.setMode(drive.getDriveType().getMode());
        response.setDriveType(type);

        DriveStatuss status = new DriveStatuss();
        status.setStatusName(drive.getDriveStatus().getStatusName());
        response.setDriveStatus(status);

        /*COLLEGE */

        CollegeDrive cd = collegeDriveRepository.findByDrive_Id(driveId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No college mapped"));

        College college = cd.getCollege();
        Collegee collegee = new Collegee();
        collegee.setCollegeName(college.getName());
        collegee.setLocation(college.getLocation());
        Tier tier = college.getTier();
        collegee.setTier(tier != null ? String.valueOf(tier.getTierNumber()) : null);
        response.setCollege(collegee);

         //jobs

        List<DriveJobb> jobs = new ArrayList<>();
        for (DriveJob dj : driveJobRepository.findByDrive(drive)) {
            DriveJobb job = new DriveJobb();
            job.setJobTitle(dj.getJob().getJobRole());
            job.setBranch(dj.getBranch() != null ? dj.getBranch().getCourseName() : null);
            job.setStreamName(dj.getStream() != null ? dj.getStream().getStreamName() : null);
            job.setPackage(dj.getPackageValue());
            job.setMin10thPercent(dj.getTenthCutOffPercentage());
            job.setMin12thPercent(dj.getTwelfthCutOffPercentage());
            job.setMinCgpa(dj.getCgpaCutoff().floatValue());
            job.setMaxBacklogs(dj.getBacklogsEligibility());
            jobs.add(job);
        }
        response.setJobs(jobs);

       //day wise panelist requirement

        List<PanelistRequirementByDay> requirementByDays = new ArrayList<>();

        for (DriveDay driveDay : driveDayRepository.findByDrive(drive)) {

            PanelistDrive pd = panelistDriveRepository.findAll()
                    .stream()
                    .filter(p -> p.getDriveDay().getId().equals(driveDay.getId()))
                    .findFirst()
                    .orElse(null);

            int hrRequired = pd != null ? pd.getPanelistHR() : 0;
            int techRequired = pd != null ? pd.getPanelistTechnical() : 0;
            int g13Required = pd != null ? pd.getPanelistG13() : 0;

            Set<Integer> hr = new HashSet<>();
            Set<Integer> tech = new HashSet<>();
            Set<Integer> g13 = new HashSet<>();

            for (PanelistAvailability pa : panelistAvailabilityRepository.findAll()) {

                if (!pa.getDriveDay().getId().equals(driveDay.getId())) continue;

                String role = pa.getEmployee().getPannelistType();
                Integer empId = pa.getEmployee().getId();

                if ("HR".equalsIgnoreCase(role)) hr.add(empId);
                else if ("TECHNICAL".equalsIgnoreCase(role)) tech.add(empId);
                else if ("G13".equalsIgnoreCase(role)) g13.add(empId);
            }

            PanelistRequirementView view = new PanelistRequirementView();
            view.setHrRequired(hrRequired);
            view.setTechnicalRequired(techRequired);
            view.setG13Required(g13Required);
            view.setHrApplied(hr.size());
            view.setTechnicalApplied(tech.size());
            view.setG13Applied(g13.size());

            PanelistRequirementByDay byDay = new PanelistRequirementByDay();
            byDay.setDate(driveDay.getDates());
            byDay.setPanelistRequirement(view);

            requirementByDays.add(byDay);
        }

        response.setPanelistDrive(requirementByDays);

        //panelist availability

        Map<Integer, PanelistAvailabilityy> availabilityMap = new HashMap<>();

        for (PanelistAvailability pa : panelistAvailabilityRepository.findAll()) {

            if (!pa.getDriveDay().getDrive().getId().equals(driveId)) continue;

            Integer empId = pa.getEmployee().getId();

            availabilityMap.putIfAbsent(empId, new PanelistAvailabilityy());
            PanelistAvailabilityy av = availabilityMap.get(empId);

            av.setEmployeeName(pa.getEmployee().getName());
            av.setRole(pa.getEmployee().getPannelistType());

            if (av.getAvailableDates() == null) {
                av.setAvailableDates(new ArrayList<>());
            }

            av.getAvailableDates().add(pa.getDriveDay().getDates());
        }

        response.setPanelistAvailabilityy(new ArrayList<>(availabilityMap.values()));

        return response;
    }
}
