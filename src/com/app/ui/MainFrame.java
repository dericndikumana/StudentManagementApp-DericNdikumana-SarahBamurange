package com.app.ui;

import javax.swing.SwingUtilities;
import com.app.model.Employee;
import com.app.service.EmployeeService;
import com.app.service.EmployeeServiceImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainFrame extends JFrame {
    
    // Components
    private JTextField txtName, txtEmail, txtSalary;
    private JComboBox<String> cmbPosition;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1; // To hold ID for update/delete

    private EmployeeService service;

    public MainFrame() {
        service = new EmployeeServiceImpl();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setTitle("Employee Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Form Panel (North) ---
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Position:"));
        String[] positions = {"Software Engineer", "Manager", "HR", "Intern"};
        cmbPosition = new JComboBox<>(positions);
        formPanel.add(cmbPosition);

        formPanel.add(new JLabel("Salary:"));
        txtSalary = new JTextField();
        formPanel.add(txtSalary);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);

        // --- Table Panel (Center) ---
        String[] columnNames = {"ID", "Name", "Email", "Position", "Salary"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Event Listeners ---
        
        // 1. Add Button Logic
        btnAdd.addActionListener(e -> {
            try {
                Employee emp = getEmployeeFromForm();
                service.addEmployee(emp);
                loadData();
                clearForm();
                JOptionPane.showMessageDialog(this, "Employee Added Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        // 2. Update Button Logic
        btnUpdate.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Select a record to update");
                return;
            }
            try {
                Employee emp = getEmployeeFromForm();
                emp.setId(selectedId); // Set the ID for the update
                service.updateEmployee(emp);
                loadData();
                clearForm();
                JOptionPane.showMessageDialog(this, "Employee Updated Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        // 3. Delete Button Logic
        btnDelete.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Select a record to delete");
                return;
            }
            try {
                service.deleteEmployee(selectedId);
                loadData();
                clearForm();
                JOptionPane.showMessageDialog(this, "Employee Deleted Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        // 4. Clear Button Logic
        btnClear.addActionListener(e -> clearForm());

        // 5. Table Row Selection Logic (Populate form when row clicked)
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    txtName.setText((String) tableModel.getValueAt(row, 1));
                    txtEmail.setText((String) tableModel.getValueAt(row, 2));
                    cmbPosition.setSelectedItem(tableModel.getValueAt(row, 3));
                    txtSalary.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                }
            }
        });
    }

    // Helper to get data from form
    private Employee getEmployeeFromForm() throws Exception {
        String name = txtName.getText();
        String email = txtEmail.getText();
        String position = (String) cmbPosition.getSelectedItem();
        
        if(name.isEmpty() || email.isEmpty() || txtSalary.getText().isEmpty()) {
            throw new Exception("All fields are required.");
        }
        
        double salary;
        try {
            salary = Double.parseDouble(txtSalary.getText());
        } catch (NumberFormatException e) {
            throw new Exception("Salary must be a valid number.");
        }

        return new Employee(0, name, email, position, salary);
    }

    // Helper to load data into table
    private void loadData() {
        try {
            tableModel.setRowCount(0); // Clear existing data
            List<Employee> employees = service.getAllEmployees();
            for (Employee emp : employees) {
                tableModel.addRow(new Object[]{
                    emp.getId(),
                    emp.getName(),
                    emp.getEmail(),
                    emp.getPosition(),
                    emp.getSalary()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    // Helper to clear form
    private void clearForm() {
        txtName.setText("");
        txtEmail.setText("");
        txtSalary.setText("");
        cmbPosition.setSelectedIndex(0);
        selectedId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        // Run UI in Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}