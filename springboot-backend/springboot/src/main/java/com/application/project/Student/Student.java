package com.application.project.Student;

import com.application.project.college.College;
import com.application.project.Course.Course;
import com.application.project.Stream.Stream;
import com.application.project.StudentDriveJob.StudentDriveJob; // Added Import
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List; // Added Import

@Entity
@Table(name = "student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ===== FOREIGN KEYS =====

    @ManyToOne
    @JoinColumn(name = "collegeID")
    private College college;

    @ManyToOne
    @JoinColumn(name = "courseId")
    private Course course;

    @ManyToOne
    @JoinColumn(name = "streamId")
    private Stream stream;

    @Column(name = "statusId")
    private Integer statusId;

    // ===== THE BRIDGE TO YOUR FRIEND'S DATA =====
    // This allows you to "view" and "update" the job name
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StudentDriveJob> studentDriveJobs;

    // ===== STUDENT DATA =====

    @Column(name = "fullName", length = 100)
    private String fullName;

    @Column(name = "firstName", length = 50)
    private String firstName;

    @Column(name = "lastName", length = 50)
    private String lastName;

    @Column(name = "gender", length = 1)
    private String gender;

    @Column(name = "cgpa", precision = 3, scale = 1)
    private BigDecimal cgpa;

    @Column(name = "resumeLink", length = 300)
    private String resumeLink;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "phoneNumber", length = 15)
    private String phoneNumber;

    @Column(name = "rollNo")
    private Integer rollNo;

    @Column(name = "batch", length = 20)
    private String batch;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "tenthPercent")
    private Integer tenthPercent;

    @Column(name = "tenthYearOfPassing")
    private Integer tenthYearOfPassing;

    @Column(name = "twelfthPercent")
    private Integer twelfthPercent;

    @Column(name = "twelfthYearOfPassing")
    private Integer twelfthYearOfPassing;

    @Column(name = "currentBacklogs")
    private Integer currentBacklogs;

    @Column(name = "alternateEmail", length = 100)
    private String alternateEmail;

    @Column(name = "alternatePhone", length = 20)
    private String alternatePhone;

    public Student() {}

    // ===== NEW GETTER & SETTER FOR THE BRIDGE =====

    public List<StudentDriveJob> getStudentDriveJobs() {
        return studentDriveJobs;
    }

    public void setStudentDriveJobs(List<StudentDriveJob> studentDriveJobs) {
        this.studentDriveJobs = studentDriveJobs;
    }

    // ===== EXISTING GETTERS & SETTERS =====

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public College getCollege() { return college; }
    public void setCollege(College college) { this.college = college; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public Stream getStream() { return stream; }
    public void setStream(Stream stream) { this.stream = stream; }

    public Integer getStatusId() { return statusId; }
    public void setStatusId(Integer statusId) { this.statusId = statusId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }

    public String getResumeLink() { return resumeLink; }
    public void setResumeLink(String resumeLink) { this.resumeLink = resumeLink; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public Integer getRollNo() { return rollNo; }
    public void setRollNo(Integer rollNo) { this.rollNo = rollNo; }

    public String getBatch() { return batch; }
    public void setBatch(String batch) { this.batch = batch; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public Integer getTenthPercent() { return tenthPercent; }
    public void setTenthPercent(Integer tenthPercent) { this.tenthPercent = tenthPercent; }

    public Integer getTenthYearOfPassing() { return tenthYearOfPassing; }
    public void setTenthYearOfPassing(Integer tenthYearOfPassing) { this.tenthYearOfPassing = tenthYearOfPassing; }

    public Integer getTwelfthPercent() { return twelfthPercent; }
    public void setTwelfthPercent(Integer twelfthPercent) { this.twelfthPercent = twelfthPercent; }

    public Integer getTwelfthYearOfPassing() { return twelfthYearOfPassing; }
    public void setTwelfthYearOfPassing(Integer twelfthYearOfPassing) { this.twelfthYearOfPassing = twelfthYearOfPassing; }

    public Integer getCurrentBacklogs() { return currentBacklogs; }
    public void setCurrentBacklogs(Integer currentBacklogs) { this.currentBacklogs = currentBacklogs; }

    public String getAlternateEmail() { return alternateEmail; }
    public void setAlternateEmail(String alternateEmail) { this.alternateEmail = alternateEmail; }

    public String getAlternatePhone() { return alternatePhone; }
    public void setAlternatePhone(String alternatePhone) { this.alternatePhone = alternatePhone; }
}