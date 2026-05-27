package com.application.project.PanelistAvailability;

import com.application.project.Employee.Employee;
import com.application.project.DriveDay.DriveDay;
import jakarta.persistence.*;

@Entity
@Table(name = "panelistavailability")
public class PanelistAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "employeeId")
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "driveDayId")
    private DriveDay driveDay;

    @Column(name = "remarks", length = 300)
    private String remarks;

    public PanelistAvailability() {}

    // --------- Getters & Setters ---------

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public DriveDay getDriveDay() {
        return driveDay;
    }

    public void setDriveDay(DriveDay driveDay) {
        this.driveDay = driveDay;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
