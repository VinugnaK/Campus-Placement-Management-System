package com.application.project.PanelistDrive;

import com.application.project.DriveDay.DriveDay;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "panelistdrive")
public class PanelistDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

   
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "driveDayId",
        nullable = false
    )
    private DriveDay driveDay;

 

    @Column(name = "panelistHR")
    private Integer panelistHR;

    @Column(name = "panelistTechnical")
    private Integer panelistTechnical;

    @Column(name = "panelistG13")
    private Integer panelistG13;


    public PanelistDrive() {
    }


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public DriveDay getDriveDay() {
        return driveDay;
    }

    public void setDriveDay(DriveDay driveDay) {
        this.driveDay = driveDay;
    }

    public Integer getPanelistHR() {
        return panelistHR;
    }

    public void setPanelistHR(Integer panelistHR) {
        this.panelistHR = panelistHR;
    }

    public Integer getPanelistTechnical() {
        return panelistTechnical;
    }

    public void setPanelistTechnical(Integer panelistTechnical) {
        this.panelistTechnical = panelistTechnical;
    }

    public Integer getPanelistG13() {
        return panelistG13;
    }

    public void setPanelistG13(Integer panelistG13) {
        this.panelistG13 = panelistG13;
    }
}