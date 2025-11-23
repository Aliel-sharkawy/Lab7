package ui;

import managers.InstructorCourseManager;
import models.Course;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InstructorDashboardFrame extends JFrame {

    private final InstructorCourseManager manager;
    private final int instructorId;

    private JTable table;
    private DefaultTableModel model;

    public InstructorDashboardFrame(InstructorCourseManager manager, int instructorId) {
        this.manager = manager;
        this.instructorId = instructorId;

        setupUI();
        loadCourses();
    }

    private void setupUI() {
        setTitle("Instructor Dashboard");
        setSize(800, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Dark blue theme
        Color bg = new Color(12, 37, 70);
        Color fg = Color.WHITE;

        getContentPane().setBackground(bg);

        model = new DefaultTableModel(new Object[]{"Course ID", "Title", "Description"}, 0);
        table = new JTable(model);
        table.setBackground(new Color(30, 60, 110));
        table.setForeground(fg);
        table.setSelectionBackground(new Color(70, 120, 200));
        table.setSelectionForeground(fg);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBackground(bg);

        JButton btnCreate = new JButton("Create Course");
        JButton btnEdit = new JButton("Edit Course");
        JButton btnDelete = new JButton("Delete Course");
        JButton btnView = new JButton("View Enrolled");

        // Add actions
        btnCreate.addActionListener(e -> createCourse());
        btnEdit.addActionListener(e -> editCourse());
        btnDelete.addActionListener(e -> deleteCourse());
        btnView.addActionListener(e -> viewEnrolled());

        // Buttons styling
        for (JButton b : new JButton[]{btnCreate, btnEdit, btnDelete, btnView}) {
            b.setBackground(new Color(70, 120, 200));
            b.setForeground(fg);
        }

        bottom.add(btnCreate);
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        bottom.add(btnView);

        add(bottom, BorderLayout.SOUTH);
    }

    private void loadCourses() {
        model.setRowCount(0);
        List<Course> all = manager.loadAllCourses();

        for (Course c : all) {
            if (c.getInstructorId() == instructorId) { // only show instructor's courses
                model.addRow(new Object[]{c.getCourseId(), c.getTitle(), c.getDescription()});
            }
        }
    }

    private void createCourse() {
        String title = JOptionPane.showInputDialog(this, "Course Title:");
        if (title == null || title.isEmpty()) return;
        String desc = JOptionPane.showInputDialog(this, "Course Description:");
        if (desc == null) desc = "";
        manager.createCourse(title, desc, instructorId);
        loadCourses();
        JOptionPane.showMessageDialog(this, "Course created successfully!");
    }

    private void editCourse() {
        int row = table.getSelectedRow();
        if (row == -1) { 
            JOptionPane.showMessageDialog(this, "Please select a course to edit."); 
            return; 
        }

        int courseId = (int) model.getValueAt(row, 0);
        String currentTitle = (String) model.getValueAt(row, 1);
        String currentDesc = (String) model.getValueAt(row, 2);

        String newTitle = JOptionPane.showInputDialog(this, "New Course Title:", currentTitle);
        if (newTitle == null || newTitle.isEmpty()) return;
        
        String newDesc = JOptionPane.showInputDialog(this, "New Course Description:", currentDesc);
        if (newDesc == null) newDesc = "";

        manager.editCourse(courseId, newTitle, newDesc);
        loadCourses();
        JOptionPane.showMessageDialog(this, "Course updated successfully!");
    }

    private void deleteCourse() {
        int row = table.getSelectedRow();
        if (row == -1) { 
            JOptionPane.showMessageDialog(this, "Please select a course to delete."); 
            return; 
        }

        int courseId = (int) model.getValueAt(row, 0);
        String courseTitle = (String) model.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "Are you sure you want to delete course: " + courseTitle + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteCourse(courseId);
            loadCourses();
            JOptionPane.showMessageDialog(this, "Course deleted successfully!");
        }
    }

    private void viewEnrolled() {
        int row = table.getSelectedRow();
        if (row == -1) { 
            JOptionPane.showMessageDialog(this, "Please select a course to view enrolled students."); 
            return; 
        }

        int courseId = (int) model.getValueAt(row, 0);
        String courseTitle = (String) model.getValueAt(row, 1);
        
        List<Integer> enrolledStudents = manager.viewEnrolledStudents(courseId);
        
        if (enrolledStudents.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No students enrolled in: " + courseTitle);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Students enrolled in: ").append(courseTitle).append("\n\n");
            for (Integer studentId : enrolledStudents) {
                sb.append("Student ID: ").append(studentId).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Enrolled Students", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}