package com.application.project.slot;

import jakarta.persistence.*;
import java.time.LocalTime;


@Entity
@Table(name = "slot")
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

   

    private LocalTime startTime;
    private LocalTime endTime;

    public Slot() {}

    // -------- Getters & Setters --------

    public Integer getId() {
        return id;
    }

  

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}
