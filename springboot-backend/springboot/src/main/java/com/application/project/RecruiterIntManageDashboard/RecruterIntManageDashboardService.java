package com.application.project.RecruiterIntManageDashboard;

import com.application.project.Interview.Interview;
import com.application.project.Interview.InterviewRepository;
import com.application.project.StudentDriveJob.StudentDriveJob;
import com.application.project.Student.Student;
import com.application.project.college.College;
import com.application.project.Employee.Employee;
import com.application.project.Employee.EmployeeRepository;
import com.application.project.context.EmployeeContext;
import com.application.project.model.InterviewDashboardItem;
import com.application.project.model.RecruiterInterviewDashboardResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@Service
public class RecruterIntManageDashboardService {

    private final InterviewRepository interviewRepository;
    private final EmployeeRepository employeeRepository;

   
    public RecruterIntManageDashboardService(
            InterviewRepository interviewRepository,
            EmployeeRepository employeeRepository) {
        this.interviewRepository = interviewRepository;
        this.employeeRepository = employeeRepository;
    }

    // auth function
    private Employee getLoggedInRecruiter() {

        Integer employeeId = EmployeeContext.get();

        if (employeeId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not logged in");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Employee not found"));

        if (!"recruiter".equalsIgnoreCase(
                employee.getEmployeeStatus().getDesignation())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only recruiters allowed");
        }

        return employee;
    }

    // main wala
    public RecruiterInterviewDashboardResponse getDashboard() {

        // auth
        getLoggedInRecruiter();

        List<Interview> interviews = interviewRepository.findAll();

        RecruiterInterviewDashboardResponse response =
                new RecruiterInterviewDashboardResponse();

        List<InterviewDashboardItem> dataList = new ArrayList<>();

        for (Interview interview : interviews) {

            //  StudentDriveJob
            StudentDriveJob sdj = interview.getStudentDriveJob();
            if (sdj == null) continue;

            // Student 
            Student student = sdj.getStudent();
            if (student == null || student.getStatusId() == null || student.getStatusId() != 1)
                continue;

            // College
            College college = student.getCollege();
            if (college == null) continue;

            // Current Round
            String roundName = null;
            if (interview.getCurrentRound() != null) {
                roundName = interview.getCurrentRound().getRoundName();
            }

            InterviewDashboardItem item = new InterviewDashboardItem();

            item.setStudentName(student.getFullName());
            item.setStudentId(student.getId());
            item.setCollegeName(college.getName());

            if (college.getTier() != null) {
                item.setCollegeTier(college.getTier().getTierNumber());
            }

            item.setCurrentRound(roundName);

            dataList.add(item);
        }

        response.setData(dataList);
        return response;
    }
}