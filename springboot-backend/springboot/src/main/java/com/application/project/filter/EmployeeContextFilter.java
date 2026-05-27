package com.application.project.filter;

import com.application.project.context.EmployeeContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class EmployeeContextFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpSession session = req.getSession(false);//reads from thee seession

        if (session != null) {
            Object employeeId = session.getAttribute("EMPLOYEE_ID");
            if (employeeId != null) {
                EmployeeContext.set((Integer) employeeId);//setting thread level context
            }
        }

        try {
            chain.doFilter(request, response);
        } finally {
            EmployeeContext.clear(); //clean up
        }
    }
}

