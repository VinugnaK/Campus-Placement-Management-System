package com.application.project.Course;

import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.context.EmployeeContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final EmployeeRepository employeeRepository;

    public CourseService(CourseRepository courseRepository, EmployeeRepository employeeRepository) {
        this.courseRepository = courseRepository;
        this.employeeRepository = employeeRepository;
    }

    // ================= AUTHENTICATION HELPER =================
    
    private Employee getLoggedInRecruiter() {
        // This gets the ID from the ThreadLocal context
        Integer employeeId = EmployeeContext.get();
        
        // If this is null, it means no Interceptor moved the Session ID to the Context
        if (employeeId == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee record not found"));

        // Only Recruiters (ID 2) are allowed
        if (emp.getEmployeeStatus() == null || emp.getEmployeeStatus().getId() != 2)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Only recruiters can manage courses");

        return emp;
    }

    // ================= SERVICE METHODS =================

    /**
     * Operation: registerNewCourse
     * Security: Recruiter Only
     */
    @Transactional
    public com.application.project.model.Course registerNewCourse(com.application.project.model.Course courseModel) {
        getLoggedInRecruiter(); 

        courseRepository.findByCourseNameIgnoreCase(courseModel.getCourseName().trim())
            .ifPresent(existing -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, 
                    "Course '" + courseModel.getCourseName() + "' already exists.");
            });

        Course entity = new Course();
        entity.setCourseName(courseModel.getCourseName().trim());

        Course saved = courseRepository.save(entity);
        return mapToModel(saved);
    }

    /**
     * Operation: fetchAllCourseDetails (DASHBOARD)
     * Security: ADDED getLoggedInRecruiter() to block public access
     */
    public List<com.application.project.model.Course> fetchAllCourseDetails() {
        getLoggedInRecruiter(); // This blocks the unauthorized dashboard view
        
        return courseRepository.findAll().stream()
                .map(this::mapToModel)
                .collect(Collectors.toList());
    }

    /**
     * Operation: findCourseInformation
     * Security: ADDED getLoggedInRecruiter()
     */
    public com.application.project.model.Course findCourseInformation(Integer id) {
        getLoggedInRecruiter(); 

        return courseRepository.findById(id)
                .map(this::mapToModel)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    @Transactional
    public com.application.project.model.Course updateCourseDetails(Integer id, com.application.project.model.Course courseModel) {
        getLoggedInRecruiter(); 

        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        courseRepository.findByCourseNameIgnoreCase(courseModel.getCourseName().trim())
            .ifPresent(duplicate -> {
                if (!duplicate.getId().equals(id)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Another course with this name already exists.");
                }
            });

        existing.setCourseName(courseModel.getCourseName().trim());
        return mapToModel(courseRepository.save(existing));
    }

    @Transactional
    public void removeCourseById(Integer id) {
        getLoggedInRecruiter(); 
        
        if (!courseRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
        
        courseRepository.deleteById(id);
    }

    // --- MAPPING HELPER ---
    private com.application.project.model.Course mapToModel(Course entity) {
        com.application.project.model.Course model = new com.application.project.model.Course();
        model.setId(entity.getId());
        model.setCourseName(entity.getCourseName());
        return model;
    }
}