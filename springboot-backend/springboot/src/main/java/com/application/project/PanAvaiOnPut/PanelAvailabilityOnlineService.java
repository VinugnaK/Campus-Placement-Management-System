//panelist opdating his availability for the online drive's
package com.application.project.PanAvaiOnPut;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.DriveDay.DriveDay;
import com.application.project.DriveDay.DriveDayRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.OnlineSlot.OnlineSlot;
import com.application.project.OnlineSlot.OnlineSlotRepository;
import com.application.project.PanelistDrive.PanelistDrive;
import com.application.project.PanelistDrive.PanelistDriveRepository;
import com.application.project.SlotDriveDay.SlotDriveDay;
import com.application.project.SlotDriveDay.SlotDriveDayRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.OnlineAvailabilityRequest;
import com.application.project.model.OnlineAvailabilityRequestSelectionsInner;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.transaction.Transactional;
import java.time.LocalTime;
import java.util.List;

@Service
public class PanelAvailabilityOnlineService {

    private final DriveRepository driveRepository;
    private final DriveDayRepository driveDayRepository;
    private final SlotDriveDayRepository slotDriveDayRepository;
    private final OnlineSlotRepository onlineSlotRepository;
    private final EmployeeRepository employeeRepository;
    private final PanelistDriveRepository panelistDriveRepository;

    public PanelAvailabilityOnlineService(
            DriveRepository driveRepository,
            DriveDayRepository driveDayRepository,
            SlotDriveDayRepository slotDriveDayRepository,
            OnlineSlotRepository onlineSlotRepository,
            EmployeeRepository employeeRepository,
            PanelistDriveRepository panelistDriveRepository) {

        this.driveRepository = driveRepository;
        this.driveDayRepository = driveDayRepository;
        this.slotDriveDayRepository = slotDriveDayRepository;
        this.onlineSlotRepository = onlineSlotRepository;
        this.employeeRepository = employeeRepository;
        this.panelistDriveRepository = panelistDriveRepository;
    }

    @Transactional
    public void updateAvailability(Integer driveId, OnlineAvailabilityRequest request) {

        //  AUTH
        Integer empId = EmployeeContext.get();
        if (empId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required");

        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"pannelist".equalsIgnoreCase(emp.getEmployeeStatus().getDesignation()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only panelists can apply");

        //  drive validation
        Drive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Drive not found"));

        if (!"ONLINE".equalsIgnoreCase(drive.getDriveType().getMode()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not an online drive");
     //  Drive status validation
        String status = drive.getDriveStatus().getStatusName();

    

        if (!"Scheduled".equalsIgnoreCase(status)) {
            throw new RuntimeException(
                    "Availability can only be updated for Scheduled drives"
            );
        }
        // ROLE of panelist
        String role = emp.getPannelistType(); // Technical / HR / G13
     //  deleting old availability
        onlineSlotRepository.deleteByEmployee_IdAndSlotDriveDay_DriveDay_Drive_Id(empId, driveId);
        
        // looping requested selections
       
        for (OnlineAvailabilityRequestSelectionsInner sel : request.getSelections()) {

            //  Find DriveDay
            DriveDay driveDay = driveDayRepository.findByDrive(drive).stream()
                    .filter(dd -> dd.getDates().equals(sel.getDate()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Drive not scheduled on " + sel.getDate()));

            //  Check Panelist requirement exists
            PanelistDrive panelistDrive = panelistDriveRepository.findByDriveDay(driveDay)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Panelist requirement missing for date " + sel.getDate()));

            //  Parse slot times
            LocalTime start = LocalTime.parse(sel.getStartTime());
            LocalTime end   = LocalTime.parse(sel.getEndTime());

            //  Find slot in SlotDriveDay
            List<SlotDriveDay> slotsOfDay = slotDriveDayRepository.findByDriveDay_Id(driveDay.getId());

            SlotDriveDay selectedSlot = slotsOfDay.stream()
                    .filter(s -> s.getSlot().getStartTime().equals(start)
                              && s.getSlot().getEndTime().equals(end))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Slot not part of drive: " + start + "-" + end));


            //  Capacity check based on role
            long alreadyApplied =
                    onlineSlotRepository
                            .countBySlotDriveDay_DriveDayAndEmployee_PannelistType(driveDay, role);

            int required = switch (role.toLowerCase()) {
                case "technical" -> panelistDrive.getPanelistTechnical();
                case "hr" -> panelistDrive.getPanelistHR();
                case "g13" -> panelistDrive.getPanelistG13();
                default -> throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid panelist role");
            };

            if (alreadyApplied >= required)
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Panelist requirement full for " + role + " on " + sel.getDate());

            //  SAVE availability
            OnlineSlot os = new OnlineSlot();
            os.setEmployee(emp);
            os.setSlotDriveDay(selectedSlot);
            onlineSlotRepository.save(os);
        }
    }
}