package com.application.project.OnlineSlot;

import com.application.project.Employee.Employee;
import com.application.project.SlotDriveDay.SlotDriveDay;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
@Entity
@Table(name = "onlineslot")
public class OnlineSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // FK → slotdriveday.id 
    @NotNull
    @ManyToOne
    @JoinColumn(name = "slotDriveDayId", nullable = false)
    private SlotDriveDay slotDriveDay;

    // FK → employee.id
    @NotNull
    @ManyToOne
    @JoinColumn(name = "employeeId", nullable = false)
    private Employee employee;

    public OnlineSlot() {}

    public Integer getId() {
        return id;
    }

    public SlotDriveDay getSlotDriveDay() {
        return slotDriveDay;
    }

    public void setSlotDriveDay(SlotDriveDay slotDriveDay) {
        this.slotDriveDay = slotDriveDay;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
}
