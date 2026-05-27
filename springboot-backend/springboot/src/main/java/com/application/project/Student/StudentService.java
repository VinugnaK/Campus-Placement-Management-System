package com.application.project.Student;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.Student;
import com.application.project.model.College;
import com.application.project.model.Course;
import com.application.project.model.Stream;
// --- NEW IMPORTS ---
import com.application.project.Job.JobRepository;
import com.application.project.DriveJob.DriveJobRepository;
import com.application.project.StudentDriveJob.StudentDriveJobRepository;
import com.application.project.StudentDriveJob.StudentDriveJob;
// -------------------
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final EmployeeRepository employeeRepository;
    // --- NEW REPOSITORIES ---
    private final JobRepository jobRepo;
    private final DriveJobRepository driveJobRepo;
    private final StudentDriveJobRepository studentDriveJobRepo;

    public StudentService(StudentRepository repository, 
                          EmployeeRepository employeeRepository,
                          JobRepository jobRepo,
                          DriveJobRepository driveJobRepo,
                          StudentDriveJobRepository studentDriveJobRepo) {
        this.repository = repository;
        this.employeeRepository = employeeRepository;
        this.jobRepo = jobRepo;
        this.driveJobRepo = driveJobRepo;
        this.studentDriveJobRepo = studentDriveJobRepo;
    }

    // ================= AUTHENTICATION HELPER =================

    private Employee getLoggedInRecruiter() {
        Integer employeeId = EmployeeContext.get();
        
        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee record not found"));

        if (emp.getEmployeeStatus() == null || emp.getEmployeeStatus().getId() != 2)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Only recruiters can manage students");

        return emp;
    }

    // ================= SERVICE METHODS =================

    public List<Student> getDashboardList() {
        getLoggedInRecruiter(); 
        
        return repository.findByStatusId(1).stream()
                .map(entity -> convertToDto(entity, false))
                .collect(Collectors.toList());
    }

    public List<Student> searchStudents(String query, String batch, String gender) {
        getLoggedInRecruiter(); 
        
        return repository.findByStatusId(1).stream()
                .filter(entity -> {
                    boolean matchesQuery = (query == null || query.isEmpty()) || 
                        (entity.getFullName() != null && entity.getFullName().toLowerCase().contains(query.toLowerCase()));
                    boolean matchesBatch = (batch == null || batch.isEmpty()) || 
                        (entity.getBatch() != null && entity.getBatch().equals(batch));
                    boolean matchesGender = (gender == null || gender.isEmpty()) || 
                        (entity.getGender() != null && entity.getGender().equalsIgnoreCase(gender));
                    return matchesQuery && matchesBatch && matchesGender;
                })
                .map(entity -> convertToDto(entity, false))
                .collect(Collectors.toList());
    }

    public Student getStudentProfile(Integer id) {
        getLoggedInRecruiter(); 

        com.application.project.Student.Student entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        return convertToDto(entity, true);
    }

    @Transactional
    public Student updateStudent(Integer id, Student dto) {
        getLoggedInRecruiter(); 

        com.application.project.Student.Student existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        // 1. Update basic personal details
        BeanUtils.copyProperties(dto, existing, "id", "college", "course", "stream", "cgpa", "status", "statusId");
        
        if (dto.getCgpa() != null) {
            existing.setCgpa(BigDecimal.valueOf(dto.getCgpa()));
        }
        
        existing.setFullName(dto.getFirstName() + " " + (dto.getLastName() != null ? dto.getLastName() : ""));
        mapNestedIdsToEntity(dto, existing);

        // 2. NEW: JOB SWITCH LOGIC (Sir's Requirement)
        if (dto.getJobName() != null && existing.getStudentDriveJobs() != null && !existing.getStudentDriveJobs().isEmpty()) {
            StudentDriveJob currentMapping = existing.getStudentDriveJobs().get(0);
            var currentDrive = currentMapping.getDriveJob().getDrive();

            // Find the requested Job inside the same Drive
            var newDriveJob = driveJobRepo.findByDrive(currentDrive).stream()
                    .filter(dj -> dj.getJob().getJobRole().equalsIgnoreCase(dto.getJobName()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected job is not available in this drive"));

            currentMapping.setDriveJob(newDriveJob);
            studentDriveJobRepo.save(currentMapping);
        }

        return convertToDto(repository.save(existing), true);
    }

    @Transactional
    public void deleteStudent(Integer id) {
        getLoggedInRecruiter(); 

        com.application.project.Student.Student entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        
        entity.setStatusId(2); 
        repository.save(entity);
    }

    // ================= HELPERS =================

    private void mapNestedIdsToEntity(Student dto, com.application.project.Student.Student entity) {
        if (dto.getCollege() != null) {
            com.application.project.college.College c = new com.application.project.college.College();
            c.setId(dto.getCollege().getId());
            entity.setCollege(c);
        }
        if (dto.getCourse() != null) {
            com.application.project.Course.Course co = new com.application.project.Course.Course();
            co.setId(dto.getCourse().getId());
            entity.setCourse(co);
        }
        if (dto.getStream() != null) {
            com.application.project.Stream.Stream s = new com.application.project.Stream.Stream();
            s.setId(dto.getStream().getId());
            entity.setStream(s);
        }
    }

    private Student convertToDto(com.application.project.Student.Student entity, boolean isFull) {
        Student dto = new Student();
        dto.setId(entity.getId());
        dto.setFullName(entity.getFullName());
        dto.setBatch(entity.getBatch());
        dto.setGender(entity.getGender());
        if (entity.getCgpa() != null) dto.setCgpa(entity.getCgpa().doubleValue());
        
        // --- VIEW LOGIC: POPULATE JOB NAME FROM MAPPING ---
        if (entity.getStudentDriveJobs() != null && !entity.getStudentDriveJobs().isEmpty()) {
            var mapping = entity.getStudentDriveJobs().get(0);
            if (mapping.getDriveJob() != null && mapping.getDriveJob().getJob() != null) {
                dto.setJobName(mapping.getDriveJob().getJob().getJobRole());
            }
        } else {
            dto.setJobName("Not Registered");
        }

        if (entity.getCollege() != null) {
            College collegeDto = new College();
            collegeDto.setId(entity.getCollege().getId());
            collegeDto.setName(entity.getCollege().getName());
            dto.setCollege(collegeDto);
        }

        if (isFull) {
            dto.setFirstName(entity.getFirstName());
            dto.setLastName(entity.getLastName());
            dto.setEmail(entity.getEmail());
            dto.setPhoneNumber(entity.getPhoneNumber());
            dto.setRollNo(entity.getRollNo());
            dto.setDob(entity.getDob());
            dto.setTenthPercent(entity.getTenthPercent());
            dto.setTwelfthPercent(entity.getTwelfthPercent());
            dto.setResumeLink(entity.getResumeLink());
            dto.setCurrentBacklogs(entity.getCurrentBacklogs());
            dto.setTenthYearOfPassing(entity.getTenthYearOfPassing());
            dto.setTwelfthYearOfPassing(entity.getTwelfthYearOfPassing());
            dto.setAlternateEmail(entity.getAlternateEmail());
            dto.setAlternatePhone(entity.getAlternatePhone());

            if (entity.getCourse() != null) {
                Course courseDto = new Course();
                courseDto.setId(entity.getCourse().getId());
                courseDto.setCourseName(entity.getCourse().getCourseName()); 
                dto.setCourse(courseDto);
            }

            if (entity.getStream() != null) {
                Stream streamDto = new Stream();
                streamDto.setId(entity.getStream().getId());
                streamDto.setStreamName(entity.getStream().getStreamName());
                dto.setStream(streamDto);
            }
        }
        return dto;
    }
}