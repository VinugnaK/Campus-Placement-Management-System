package com.application.project.StudentDriveJob;

import com.application.project.DriveJob.DriveJob;
import com.application.project.Student.Student;
import jakarta.persistence.*;

@Entity
@Table(name = "studentdrivejob")
public class StudentDriveJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // FK → drivejob.id
    @ManyToOne
    @JoinColumn(name = "driveJobId")
    private DriveJob driveJob;

    // FK → student.id
    @ManyToOne
    @JoinColumn(name = "studentId")
    private Student student;

    public StudentDriveJob() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public DriveJob getDriveJob() {
        return driveJob;
    }

    public void setDriveJob(DriveJob driveJob) {
        this.driveJob = driveJob;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
}
