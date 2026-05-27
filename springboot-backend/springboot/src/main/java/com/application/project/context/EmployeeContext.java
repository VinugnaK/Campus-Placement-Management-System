package com.application.project.context;
//this file is for thread level context holder that stores the currently logged in employeeID for the duration of a single HTTP request.
public class EmployeeContext {

    private static final ThreadLocal<Integer> EMPLOYEE_ID = new ThreadLocal<>();

    public static void set(Integer id) {
        EMPLOYEE_ID.set(id);
    }

    public static Integer get() {
        return EMPLOYEE_ID.get();
    }

    public static void clear() {
        EMPLOYEE_ID.remove();
    }
}
