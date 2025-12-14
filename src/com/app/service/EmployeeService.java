package com.app.service;

import com.app.model.Employee;
import java.util.List;

public interface EmployeeService {
    void addEmployee(Employee emp) throws Exception;
    List<Employee> getAllEmployees() throws Exception;
    void updateEmployee(Employee emp) throws Exception;
    void deleteEmployee(int id) throws Exception;
    boolean validateEmail(String email);
}