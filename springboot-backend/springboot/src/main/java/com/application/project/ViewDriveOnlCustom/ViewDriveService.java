//viewing an online drive from recruiter
package com.application.project.ViewDriveOnlCustom;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveJob.DriveJob;
import com.application.project.DriveJob.DriveJobRepository;
import com.application.project.collegedrive.CollegeDrive;
import com.application.project.collegedrive.CollegeDriveRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.college.College;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.SlotDriveDay.SlotDriveDay;
import com.application.project.SlotDriveDay.SlotDriveDayRepository;
import com.application.project.slot.Slot;
import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.model.*;
import com.application.project.tier.Tier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
public class ViewDriveService {

    private final DriveRepository driveRepository;
    private final CollegeDriveRepository collegeDriveRepository;
    private final DriveJobRepository driveJobRepository;
    private final PanelistDriveRepository panelistDriveRepository;
    private final DriveDayRepository driveDayRepository;
    private final SlotDriveDayRepository slotDriveDayRepository;
    private final OnlineSlotRepository onlineSlotRepository;


    public ViewDriveService(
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

    public OnlineDriveViewResponse getOnlineDriveView(Integer driveId) {

   
    	
    	
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Drive not found"));

        if (drive.getDriveType() == null ||
                !"ONLINE".equalsIgnoreCase(drive.getDriveType().getMode())) {
            throw new RuntimeException("This is not an online drive");
        }

        OnlineDriveViewResponse response = new OnlineDriveViewResponse();

        response.setStartDate(drive.getStartDate());
        response.setEndDate(drive.getEndDate());

        DriveTypeon driveType = new DriveTypeon();
        driveType.setMode(drive.getDriveType().getMode());
        response.setDriveType(driveType);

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

        response.setCollege(colleges);


        
        
        List<DriveJobb> jobs = new ArrayList<>();

        for (DriveJob dj : driveJobRepository.findByDrive(drive)) {
            DriveJobb job = new DriveJobb();

            job.setJobTitle(dj.getJob().getJobRole());
            job.setBranch(dj.getBranch() != null ? dj.getBranch().getCourseName() : null);
            job.setStreamName(dj.getStream() != null ? dj.getStream().getStreamName() : null);
            job.setPackage(dj.getPackageValue());
            job.setMin10thPercent(dj.getTenthCutOffPercentage());
            job.setMin12thPercent(dj.getTwelfthCutOffPercentage());
            job.setMinCgpa(
                    dj.getCgpaCutoff() != null ? dj.getCgpaCutoff().floatValue() : null
            );
            job.setMaxBacklogs(dj.getBacklogsEligibility());

            jobs.add(job);
        }

        response.setJobs(jobs);

        
     //  DAY-WISE PANELIST REQUIREMENT 
        List<PanelistRequirementByDay> requirementByDays = new ArrayList<>();

        for (DriveDay driveDay : driveDayRepository.findByDrive(drive)) {

            // find panelistdrive for this day (if any)
            PanelistDrive pd = panelistDriveRepository.findAll()
                    .stream()
                    .filter(p -> p.getDriveDay().getId().equals(driveDay.getId()))
                    .findFirst()
                    .orElse(null);

            int hrRequired = 0;
            int techRequired = 0;
            int g13Required = 0;

            if (pd != null) {
                hrRequired = pd.getPanelistHR();
                techRequired = pd.getPanelistTechnical();
                g13Required = pd.getPanelistG13();
            }

            // DISTINCT employee sets per role
            Set<Integer> hrEmployees = new HashSet<>();
            Set<Integer> techEmployees = new HashSet<>();
            Set<Integer> g13Employees = new HashSet<>();

            // slotDriveDay IDs for this day
            List<Integer> slotDriveDayIds = new ArrayList<>();
            for (SlotDriveDay sdd : slotDriveDayRepository.findAll()) {
                if (sdd.getDriveDay().getId().equals(driveDay.getId())) {
                    slotDriveDayIds.add(sdd.getId());
                }
            }

            // count DISTINCT employees per role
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
            view.setHrRequired(hrRequired);
            view.setTechnicalRequired(techRequired);
            view.setG13Required(g13Required);

            view.setHrApplied(hrEmployees.size());
            view.setTechnicalApplied(techEmployees.size());
            view.setG13Applied(g13Employees.size());

            PanelistRequirementByDay byDay = new PanelistRequirementByDay();
            byDay.setDate(driveDay.getDates());
            byDay.setPanelistRequirement(view);

            requirementByDays.add(byDay);
        }

        response.setPanelistDrive(requirementByDays);
        
        List<DriveDaySlott> driveDaySlots = new ArrayList<>();

        for (DriveDay driveDay : driveDayRepository.findAll()) {

            if (!driveDay.getDrive().getId().equals(driveId)) {
                continue;
            }

           
            DriveDayy driveDayy = new DriveDayy();
            driveDayy.setDriveDate(driveDay.getDates());

            List<Slott> slottList = new ArrayList<>();

            for (SlotDriveDay sdd : slotDriveDayRepository.findAll()) {

                if (!sdd.getDriveDay().getId().equals(driveDay.getId())) {
                    continue;
                }

                Slot slot = sdd.getSlot();

                Slott slott = new Slott();
                slott.setStartTime(slot.getStartTime().toString());
                slott.setEndTime(slot.getEndTime().toString());

                slottList.add(slott);
            }

            if (!slottList.isEmpty()) {
                DriveDaySlott dds = new DriveDaySlott();
                dds.setDriveDay(driveDayy);
                dds.setSlots(slottList);
                driveDaySlots.add(dds);
            }
        }

        response.setSlots(driveDaySlots);
    
        
        
        
     List<OnlineSlott> onlineSlots = new ArrayList<>();

     for (OnlineSlot os : onlineSlotRepository.findAll()) {

         SlotDriveDay sdd = os.getSlotDriveDay();
         DriveDay driveDay = sdd.getDriveDay();

         // Only this drive
         if (!driveDay.getDrive().getId().equals(driveId)) {
             continue;
         }

         OnlineSlott onlineSlott = new OnlineSlott();

         //  DATE
         onlineSlott.setDate(driveDay.getDates());

         //  SLOT TIME
         onlineSlott.setStartTime(
                 sdd.getSlot().getStartTime().toString()
         );
         onlineSlott.setEndTime(
                 sdd.getSlot().getEndTime().toString()
         );

         // EMPLOYEE
         onlineSlott.setEmployeeName(
                 os.getEmployee().getName()
         );
         onlineSlott.setRole(
                 os.getEmployee().getPannelistType()
         );

         onlineSlots.add(onlineSlott);
     }

     response.setOnlineslots(onlineSlots);


        return response;
    }
}
