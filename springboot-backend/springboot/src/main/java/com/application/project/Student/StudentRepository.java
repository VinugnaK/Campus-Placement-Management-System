package com.application.project.Student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

    /**
     * This method is critical for the Dashboard.
     * It allows us to fetch only "Active" students (statusId = 1)
     * and ignore "Soft Deleted" students (statusId = 2).
     */
    List<Student> findByStatusId(Integer statusId);

    /**
     * Used by your friend's StudRegService to ensure a student 
     * isn't registered twice with the same email.
     */
    boolean existsByEmail(String email);

    /**
     * Optional: If you want to ensure getStudentById only finds 
     * active students at the database level.
     */
    Optional<Student> findByIdAndStatusId(Integer id, Integer statusId);
   
    List<Student> findByCollege_Id(Integer collegeId);
}