package com.application.project.SlotDriveDay;

import com.application.project.slot.Slot;
import com.application.project.DriveDay.DriveDay;
import jakarta.persistence.*;

@Entity
@Table(name = "slotdriveday")
public class SlotDriveDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // FK → driveDay.id
    @ManyToOne
    @JoinColumn(name = "driveDayId", referencedColumnName = "id", nullable = false)
    private DriveDay driveDay;

    // FK → slot.id
    @ManyToOne
    @JoinColumn(name = "slotId", referencedColumnName = "id", nullable = false)
    private Slot slot;

    public SlotDriveDay() {}

    // -------- Getters & Setters --------

    public Integer getId() {
        return id;
    }

    public DriveDay getDriveDay() {
        return driveDay;
    }

    public void setDriveDay(DriveDay driveDay) {
        this.driveDay = driveDay;
    }

    public Slot getSlot() {
        return slot;
    }

    public void setSlot(Slot slot) {
        this.slot = slot;
    }
}

