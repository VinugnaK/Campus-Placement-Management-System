package com.application.project.Employee;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendEmployeeCredentials(String toEmail, String employeeName, String password) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Your Employee Account Has Been Created");
        message.setText(
                "Hello " + employeeName + ",\n\n" +
                "Your employee account has been created.\n" +
                "Email: " + toEmail + "\n" +
                "Temporary Password: " + password + "\n\n" +
                "Please log in and change your password."
        );
        mailSender.send(message);
    }
}
