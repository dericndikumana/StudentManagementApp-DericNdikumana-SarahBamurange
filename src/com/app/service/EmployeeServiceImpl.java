package com.app.service;

import com.app.db.DBConnection;
import com.app.model.Employee;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class EmployeeServiceImpl implements EmployeeService {

    // Regex for Email Validation
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    @Override
    public boolean validateEmail(String email) {
        return Pattern.compile(EMAIL_REGEX).matcher(email).matches();
    }

    @Override
    public void addEmployee(Employee emp) throws Exception {
        if (!validateEmail(emp.getEmail())) {
            throw new Exception("Invalid Email Format");
        }

        String sql = "INSERT INTO employees (name, email, position, salary) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getEmail());
            pstmt.setString(3, emp.getPosition());
            pstmt.setDouble(4, emp.getSalary());
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Employee> getAllEmployees() throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employees";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Employee emp = new Employee(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("position"),
                    rs.getDouble("salary")
                );
                list.add(emp);
            }
        }
        return list;
    }

    @Override
    public void updateEmployee(Employee emp) throws Exception {
        if (!validateEmail(emp.getEmail())) {
            throw new Exception("Invalid Email Format");
        }

        String sql = "UPDATE employees SET name=?, email=?, position=?, salary=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getEmail());
            pstmt.setString(3, emp.getPosition());
            pstmt.setDouble(4, emp.getSalary());
            pstmt.setInt(5, emp.getId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteEmployee(int id) throws Exception {
        String sql = "DELETE FROM employees WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}