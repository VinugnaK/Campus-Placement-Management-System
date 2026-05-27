package com.application.project.StudentListFromDrive;

import com.application.project.Drive.Drive;
import com.application.project.Drive.DriveRepository;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.Interview.Interview;
import com.application.project.Interview.InterviewRepository;
import com.application.project.Student.Student;
import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.StudentDriveJob.StudentDriveJobRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.DriveStudentResponse;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class StudentListFromDriveService {

    private final StudentDriveJobRepository studentDriveJobRepository;
    private final EmployeeRepository employeeRepository;
    private final DriveRepository driveRepository;
    private final InterviewRepository interviewRepository;

    public StudentListFromDriveService(
            StudentDriveJobRepository studentDriveJobRepository,
            EmployeeRepository employeeRepository,
            DriveRepository driveRepository,
            InterviewRepository interviewRepository
    ) {
        this.studentDriveJobRepository = studentDriveJobRepository;
        this.employeeRepository = employeeRepository;
        this.driveRepository = driveRepository;
        this.interviewRepository = interviewRepository;
    }

    @Transactional
    public List<DriveStudentResponse> getStudentsByDriveId(Long driveId) {

        Integer employeeId = EmployeeContext.get();

        if (employeeId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"recruiter".equalsIgnoreCase(employee.getEmployeeStatus().getDesignation())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only recruiters can view students in a drive");
        }

        Drive drive = driveRepository.findById(driveId.intValue())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Drive not found"));

        List<StudentDriveJob> studentDriveJobs =
                studentDriveJobRepository.findByDriveJob_Drive_Id(drive.getId());

        List<DriveStudentResponse> responseList = new ArrayList<>();

        for (StudentDriveJob studentDriveJob : studentDriveJobs) {

            Student student = studentDriveJob.getStudent();

            DriveStudentResponse response = new DriveStudentResponse();

            response.setStudentDriveJobId(Long.valueOf(studentDriveJob.getId()));
            response.setStudentId(Long.valueOf(student.getId()));
            response.setFullName(student.getFullName());

            if (student.getCollege() != null) {
                response.setCollegeName(student.getCollege().getName());

                if (student.getCollege().getTier() != null) {
                    response.setTier(student.getCollege().getTier().getId());
                }
            }

            Interview interview = interviewRepository
                    .findByStudentDriveJob_Id(studentDriveJob.getId())
                    .orElse(null);

            if (interview != null && interview.getCurrentRound() != null) {
                response.setCurrentRound(interview.getCurrentRound().getRoundName());
            } else {
                response.setCurrentRound("Unknown");
            }

            responseList.add(response);
        }

        return responseList;
    }
}