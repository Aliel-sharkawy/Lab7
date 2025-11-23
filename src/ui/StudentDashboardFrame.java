package ui;

import managers.JsonDatabaseManager;
import managers.StudentFeaturesManager;
import managers.UserAccountManager;
import models.Course;
import models.Lesson;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboardFrame extends JFrame {

    private final StudentFeaturesManager manager;
    private final int studentId;
    private final JsonDatabaseManager dbManager;

    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JLabel welcomeLabel;

    public StudentDashboardFrame(JsonDatabaseManager db, int studentId) {
        this.dbManager = db;
        this.manager = new StudentFeaturesManager(db);
        this.studentId = studentId;

        setupUI();
        loadCourses();
    }

    private void setupUI() {
        setTitle("Student Dashboard - Learning Management System");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Apply Person 3's color scheme
        Color bgColor = new Color(240, 240, 240);
        Color primaryColor = new Color(70, 130, 180);
        Color accentColor = new Color(255, 0, 0);
        Color panelColor = new Color(255, 255, 255);
        
        getContentPane().setBackground(bgColor);
        getContentPane().setLayout(new BorderLayout(10, 10));

        // Header Panel (Person 3's style)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(primaryColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        welcomeLabel = new JLabel("Welcome, Student!", JLabel.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        
        JLabel titleLabel = new JLabel("My Learning Dashboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        // Courses Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(panelColor);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY), 
            "Available Courses"
        ));

        tableModel = new DefaultTableModel(new Object[]{"Course ID", "Title", "Description", "Lessons", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        courseTable = new JTable(tableModel);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.setRowHeight(25);
        courseTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);

        // Control Panel (Person 3's button styling)
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(bgColor);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnEnroll = createStyledButton("Enroll in Course", primaryColor);
        btnEnroll.addActionListener(e -> enrollInCourse());

        JButton btnViewLessons = createStyledButton("View Lessons", new Color(60, 179, 113));
        btnViewLessons.addActionListener(e -> viewLessons());

        JButton btnRefresh = createStyledButton("Refresh", new Color(106, 90, 205));
        btnRefresh.addActionListener(e -> loadCourses());

        JButton btnLogout = createStyledButton("Logout", accentColor);
        btnLogout.addActionListener(e -> logout());

        controlPanel.add(btnEnroll);
        controlPanel.add(btnViewLessons);
        controlPanel.add(btnRefresh);
        controlPanel.add(btnLogout);

        add(controlPanel, BorderLayout.SOUTH);

        // Status Panel
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(bgColor);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        
        JLabel instructionLabel = new JLabel("Select a course to enroll or view lessons");
        instructionLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        instructionLabel.setForeground(Color.DARK_GRAY);
        statusPanel.add(instructionLabel);

        add(statusPanel, BorderLayout.NORTH);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker()),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        
        // Add hover effect (Person 3's enhanced UX)
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }

    private void loadCourses() {
        tableModel.setRowCount(0);
        List<Course> availableCourses = manager.getAvailableCourses(studentId);

        for (Course course : availableCourses) {
            int lessonCount = course.getLessons() != null ? course.getLessons().size() : 0;
            
            // FIXED: Check enrollment status using the database directly
            boolean isEnrolled = dbManager.readAllUsers().stream()
                    .filter(user -> user.getUserId() == studentId)
                    .findFirst()
                    .map(user -> {
                        if (user instanceof models.Student) {
                            return ((models.Student) user).getEnrolledCourses().contains(course.getCourseId());
                        }
                        return false;
                    })
                    .orElse(false);
            
            String status = isEnrolled ? "Enrolled" : "Available";
            
            tableModel.addRow(new Object[]{
                course.getCourseId(), 
                course.getTitle(), 
                course.getDescription(),
                lessonCount + " lessons",
                status
            });
        }
        
        welcomeLabel.setText("Welcome! " + availableCourses.size() + " courses available");
    }

    private void enrollInCourse() {
        int row = courseTable.getSelectedRow();
        if (row == -1) { 
            JOptionPane.showMessageDialog(this, 
                "Please select a course to enroll in.", 
                "No Course Selected", 
                JOptionPane.WARNING_MESSAGE);
            return; 
        }

        int courseId = (int) tableModel.getValueAt(row, 0);
        String courseTitle = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "<html><b>Enroll in:</b> " + courseTitle + "</html>",
            "Confirm Enrollment",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = manager.enrollInCourse(studentId, courseId);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "<html><b>Success!</b><br>You are now enrolled in:<br>" + courseTitle + "</html>", 
                    "Enrollment Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadCourses(); // Refresh the list
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Unable to enroll. You may already be enrolled in this course.", 
                    "Enrollment Failed", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viewLessons() {
        int row = courseTable.getSelectedRow();
        if (row == -1) { 
            JOptionPane.showMessageDialog(this, 
                "Please select a course to view lessons.", 
                "No Course Selected", 
                JOptionPane.WARNING_MESSAGE);
            return; 
        }

        int courseId = (int) tableModel.getValueAt(row, 0);
        String courseTitle = (String) tableModel.getValueAt(row, 1);

        // Get lessons from backend
        List<Lesson> lessons = manager.getLessons(courseId);

        if (lessons.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No lessons available for: " + courseTitle, 
                "No Lessons", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Create lesson selection dialog with Person 3's styling
        DefaultListModel<String> lessonListModel = new DefaultListModel<>();
        for (Lesson lesson : lessons) {
            String status = dbManager.hasStudentCompletedLesson(studentId, courseId, lesson.getLessonId()) 
                ? " ✓ Completed" : " ○ Pending";
            lessonListModel.addElement(lesson.getLessonId() + ". " + lesson.getTitle() + " - " + status);
        }

        JList<String> lessonList = new JList<>(lessonListModel);
        lessonList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lessonList.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel lessonPanel = new JPanel(new BorderLayout());
        lessonPanel.add(new JLabel("<html><b>Select a lesson to view:</b></html>"), BorderLayout.NORTH);
        lessonPanel.add(new JScrollPane(lessonList), BorderLayout.CENTER);

        int option = JOptionPane.showConfirmDialog(
            this,
            lessonPanel,
            "Lessons - " + courseTitle,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (option == JOptionPane.OK_OPTION) {
            int selectedIndex = lessonList.getSelectedIndex();
            if (selectedIndex != -1) {
                Lesson selectedLesson = lessons.get(selectedIndex);
                openLessonViewer(courseId, courseTitle, selectedLesson);
            }
        }
    }

    private void openLessonViewer(int courseId, String courseName, Lesson lesson) {
        boolean isCompleted = dbManager.hasStudentCompletedLesson(studentId, courseId, lesson.getLessonId());
        
        // Use Person 3's beautiful LessonViewFrame
        LessonViewFrame lessonViewer = new LessonViewFrame();
        
        String[] resources = {"PDF Guide", "Video Tutorial", "Code Examples", "Exercise Files"};
        
        lessonViewer.loadLessonData(
            String.valueOf(lesson.getLessonId()),
            lesson.getTitle(),
            lesson.getContent(),
            courseName,
            resources,
            isCompleted
        );
        
        // Enhanced complete button with real backend integration
        lessonViewer.completeButton.addActionListener(e -> {
            boolean success = dbManager.saveLessonProgress(studentId, courseId, lesson.getLessonId());
            if (success) {
                lessonViewer.completeButton.setText("Completed ✓");
                lessonViewer.completeButton.setEnabled(false);
                lessonViewer.completeButton.setBackground(new Color(76, 175, 80));
                JOptionPane.showMessageDialog(lessonViewer, 
                    "🎉 Congratulations!\nYou've completed this lesson!", 
                    "Lesson Completed", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });

        lessonViewer.setVisible(true);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // You can add cleanup logic here if needed
            new LoginFrame(new UserAccountManager("data/users.json")).setVisible(true);
            this.dispose();
        }
    }
}