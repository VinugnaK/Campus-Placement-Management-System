package com.application.project.Employee;

import com.application.project.EmployeeStatus.EmployeeStatus;
import com.application.project.employmentstatus.EmploymentStatus;
import com.fasterxml.jackson.annotation.JsonProperty; // Add this import
import jakarta.persistence.*;

@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "phoneNumber")
    private String phoneNumber;

    @Column(name = "email", unique = true) // Added unique constraint for login safety
    private String email;

    @Column(name = "gender")
    private String gender;

    @Column(name = "level")
    private String level;

    /**
     * PASSWORD FIELD
     * access = JsonProperty.Access.WRITE_ONLY ensures the password hash 
     * is not leaked in GET responses.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", nullable = false)
    private String password; 

    @ManyToOne
    @JoinColumn(name = "employeeStatusId", referencedColumnName = "id")
    private EmployeeStatus employeeStatus;

    @ManyToOne
    @JoinColumn(name = "employmentStatusId", referencedColumnName = "id")
    private EmploymentStatus employmentStatus;

    @Column(name = "bu")
    private String bu;

    @Column(name = "pannelistType")
    private String pannelistType;

    // Empty constructor
    public Employee() {}

    // ----------------- Getter & Setter (No changes needed here) -----------------
    
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public EmployeeStatus getEmployeeStatus() { return employeeStatus; }
    public void setEmployeeStatus(EmployeeStatus employeeStatus) { this.employeeStatus = employeeStatus; }

    public EmploymentStatus getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(EmploymentStatus employmentStatus) { this.employmentStatus = employmentStatus; }

    public String getBu() { return bu; }
    public void setBu(String bu) { this.bu = bu; }

    public String getPannelistType() { return pannelistType; }
    public void setPannelistType(String pannelistType) { this.pannelistType = pannelistType; }
}