
package com.application.project.status;

import jakarta.persistence.*;

@Entity
@Table(name = "status")
public class Status {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer id;

@Column(name = "statusName", nullable = false, unique = true)
private String statusName;

// Constructors
public Status() {}

public Status(String statusName) {
this.statusName = statusName;
}

// Getters & Setters
public Integer getId() {
return id;
}

public void setId(Integer id) {
this.id = id;
}

public String getStatusName() {
return statusName;
}

public void setStatusName(String statusName) {
this.statusName = statusName;
}
}

