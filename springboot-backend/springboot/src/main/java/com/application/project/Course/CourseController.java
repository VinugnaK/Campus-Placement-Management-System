package com.application.project.Course;

import com.application.project.api.CoursesApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class CourseController implements CoursesApi {

    @Autowired
    private CourseService courseService;

    /**
     * Meaningful Name: registerNewCourse
     */
    @Override
    public ResponseEntity<com.application.project.model.Course> registerNewCourse(com.application.project.model.Course courseModel) {
        com.application.project.model.Course saved = courseService.registerNewCourse(courseModel);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    /**
     * Meaningful Name: fetchAllCourseDetails
     */
    @Override
    public ResponseEntity<List<com.application.project.model.Course>> fetchAllCourseDetails() {
        List<com.application.project.model.Course> courses = courseService.fetchAllCourseDetails();
        return ResponseEntity.ok(courses);
    }

    /**
     * Meaningful Name: removeCourseById
     */
    @Override
    public ResponseEntity<Void> removeCourseById(Integer id) {
        courseService.removeCourseById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Meaningful Name: findCourseInformation
     */
    @Override
    public ResponseEntity<com.application.project.model.Course> findCourseInformation(Integer id) {
        com.application.project.model.Course courseModel = courseService.findCourseInformation(id);
        if (courseModel != null) {
            return ResponseEntity.ok(courseModel);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Meaningful Name: updateCourseDetails
     */
    @Override
    public ResponseEntity<com.application.project.model.Course> updateCourseDetails(Integer id, com.application.project.model.Course courseModel) {
        com.application.project.model.Course updated = courseService.updateCourseDetails(id, courseModel);
        return ResponseEntity.ok(updated);
    }
}