package com.application.project.Interview;

import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.DetailedRound.DetailedRound;
import com.application.project.InterviewStatus.InterviewStatus;
import com.application.project.PanelistAvailability.PanelistAvailability;
import com.application.project.OnlineSlot.OnlineSlot;

import jakarta.persistence.*;

@Entity
@Table(name = "interview")
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // FK → studentdrivejob.id
    @ManyToOne
    @JoinColumn(name = "studDriveJobId")
    private StudentDriveJob studentDriveJob;

    // FK → detailedround.id
    @ManyToOne
    @JoinColumn(name = "currentRound")
    private DetailedRound currentRound;

    // FK → interviewstatus.id
    @ManyToOne
    @JoinColumn(name = "interviewStatusId")
    private InterviewStatus interviewStatus;

    @Column(name = "interviewLink", length = 300)
    private String interviewLink;

    @Column(name = "heLink", length = 300)
    private String heLink;

    @Column(name = "totalMarks")
    private Integer totalMarks;

    @Column(name = "totalPercentage")
    private Integer totalPercentage;

    // FK → panelistavailability.id
    @ManyToOne
    @JoinColumn(name = "panelistAvailabilityId")
    private PanelistAvailability panelistAvailability;

    // FK → onlineslot.id
    @ManyToOne
    @JoinColumn(name = "onlineSlotId")
    private OnlineSlot onlineSlot;

    public Interview() {}

    // -------- Getters & Setters --------

    public Integer getId() {
        return id;
    }

    public StudentDriveJob getStudentDriveJob() {
        return studentDriveJob;
    }

    public void setStudentDriveJob(StudentDriveJob studentDriveJob) {
        this.studentDriveJob = studentDriveJob;
    }

    public DetailedRound getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(DetailedRound currentRound) {
        this.currentRound = currentRound;
    }

    public InterviewStatus getInterviewStatus() {
        return interviewStatus;
    }

    public void setInterviewStatus(InterviewStatus interviewStatus) {
        this.interviewStatus = interviewStatus;
    }

    public String getInterviewLink() {
        return interviewLink;
    }

    public void setInterviewLink(String interviewLink) {
        this.interviewLink = interviewLink;
    }

    public String getHeLink() {
        return heLink;
    }

    public void setHeLink(String heLink) {
        this.heLink = heLink;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

    public Integer getTotalPercentage() {
        return totalPercentage;
    }

    public void setTotalPercentage(Integer totalPercentage) {
        this.totalPercentage = totalPercentage;
    }

    public PanelistAvailability getPanelistAvailability() {
        return panelistAvailability;
    }

    public void setPanelistAvailability(PanelistAvailability panelistAvailability) {
        this.panelistAvailability = panelistAvailability;
    }

    public OnlineSlot getOnlineSlot() {
        return onlineSlot;
    }

    public void setOnlineSlot(OnlineSlot onlineSlot) {
        this.onlineSlot = onlineSlot;
    }
}
