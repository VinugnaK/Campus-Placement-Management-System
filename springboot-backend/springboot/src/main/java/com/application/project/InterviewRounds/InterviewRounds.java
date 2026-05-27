package com.application.project.InterviewRounds;

import jakarta.persistence.*;

import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.DetailedRound.DetailedRound;
import com.application.project.InterviewStatus.InterviewStatus;
import com.application.project.PanelistAvailability.PanelistAvailability;
import com.application.project.OnlineSlot.OnlineSlot;

@Entity
@Table(name = "interviewrounds")
public class InterviewRounds {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // FK → student_drive_job.id
    @ManyToOne
    @JoinColumn(name = "studDriveJobId", referencedColumnName = "id")
    private StudentDriveJob studentDriveJob;

    // FK → detailedround.id  (ROUND ID)
    @ManyToOne
    @JoinColumn(name = "roundId", referencedColumnName = "id")
    private DetailedRound detailedRound;

    @Column(name = "totalScore")
    private Integer totalScore;

    @Column(name = "feedback")
    private String feedback;

    // FK → interviewstatus.id
    @ManyToOne
    @JoinColumn(name = "interviewStatusId", referencedColumnName = "id")
    private InterviewStatus interviewStatus;

    @Column(name = "detailedScore")
    private String detailedScore;

    @Column(name = "techSkillsRecommendation")
    private String techSkillsRecommendation;

    @ManyToOne
    @JoinColumn(name = "panelistAvailabilityId", referencedColumnName = "id")
    private PanelistAvailability panelistAvailability;

    @ManyToOne
    @JoinColumn(name = "onlineSlotId", referencedColumnName = "id")
    private OnlineSlot onlineSlot;

    // getters/setters…
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public StudentDriveJob getStudentDriveJob() { return studentDriveJob; }
    public void setStudentDriveJob(StudentDriveJob studentDriveJob) { this.studentDriveJob = studentDriveJob; }
    public DetailedRound getDetailedRound() { return detailedRound; }
    public void setDetailedRound(DetailedRound detailedRound) { this.detailedRound = detailedRound; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public InterviewStatus getInterviewStatus() { return interviewStatus; }
    public void setInterviewStatus(InterviewStatus interviewStatus) { this.interviewStatus = interviewStatus; }
    public String getDetailedScore() { return detailedScore; }
    public void setDetailedScore(String detailedScore) { this.detailedScore = detailedScore; }
    public String getTechSkillsRecommendation() { return techSkillsRecommendation; }
    public void setTechSkillsRecommendation(String techSkillsRecommendation) { this.techSkillsRecommendation = techSkillsRecommendation; }
    public PanelistAvailability getPanelistAvailability() { return panelistAvailability; }
    public void setPanelistAvailability(PanelistAvailability panelistAvailability) { this.panelistAvailability = panelistAvailability; }
    public OnlineSlot getOnlineSlot() { return onlineSlot; }
    public void setOnlineSlot(OnlineSlot onlineSlot) { this.onlineSlot = onlineSlot; }
}
