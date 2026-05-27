package com.application.project.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {

    /**
     * DUPLICATION CHECK: Finds a course by name while ignoring case.
     * Essential for the Service to verify if a name is already taken.
     */
    Optional<Course> findByCourseNameIgnoreCase(String courseName);

    /**
     * EXISTENCE CHECK: Quick boolean check for simple validation.
     */
    boolean existsByCourseNameIgnoreCase(String courseName);

    /**
     * EXACT LOOKUP: Standard lookup by exact name string.
     */
    Optional<Course> findByCourseName(String courseName);
}