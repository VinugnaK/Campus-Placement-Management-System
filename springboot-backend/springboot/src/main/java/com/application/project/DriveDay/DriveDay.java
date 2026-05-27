package com.application.project.DriveDay;

import com.application.project.Drive.Drive;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "driveday")
public class DriveDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "driveId", nullable = false)
    private Drive drive;

    @Column(nullable = false)
    private LocalDate dates;

    public DriveDay() {}

    public Integer getId() {
        return id;
    }

    public Drive getDrive() {
        return drive;
    }

    public void setDrive(Drive drive) {
        this.drive = drive;
    }

    public LocalDate getDates() {
        return dates;
    }

    public void setDates(LocalDate dates) {
        this.dates = dates;
    }
    public void setId(Integer id) {
        this.id = id;
    }
}
