package com.application.project.Student;

import com.application.project.api.StudentsApi;
import com.application.project.model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StudentController implements StudentsApi {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Override
    public ResponseEntity<List<Student>> getStudentList() {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(studentService.getDashboardList());
    }

    @Override
    public ResponseEntity<List<Student>> searchStudents(String query, String batch, String gender) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(studentService.searchStudents(query, batch, gender));
    }

    @Override
    public ResponseEntity<Student> getStudentProfile(Integer id) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(studentService.getStudentProfile(id));
    }

    @Override
    public ResponseEntity<Student> updateStudentProfile(Integer id, Student student) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(studentService.updateStudent(id, student));
    }

    @Override
    public ResponseEntity<Void> removeStudent(Integer id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Student> registerStudentt(Student student) {
        // Block: Registration logic handled by another service
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}