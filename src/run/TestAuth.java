package run;

import managers.JsonDatabaseManager;
import managers.UserAccountManager;
import models.Course;
import models.Lesson;
import ui.LoginFrame;
import ui.SignupFrame;

import javax.swing.*;

public class TestAuth {
    public static void main(String[] args) {
System.out.println("🚀 Starting Learning Management System Test...");
        
        // Initialize managers
        JsonDatabaseManager dbManager = new JsonDatabaseManager();
        UserAccountManager userManager = new UserAccountManager("data/users.json");
        
        // Test 1: Check if data files are created
        System.out.println("✅ Database manager initialized");
        
        // Test 2: Create sample data for testing
        createSampleData(dbManager);
        
        // Test 3: Launch the application
        System.out.println("🎯 Launching Login Frame...");
        
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(userManager);
            loginFrame.setVisible(true);
            
            // Optional: Auto-open signup frame for testing
            // Uncomment the line below to test signup directly
            // new SignupFrame(userManager).setVisible(true);
        });
    }
    
    private static void createSampleData(JsonDatabaseManager dbManager) {
        System.out.println("📝 Creating sample data...");
        
        // Create sample courses if they don't exist
        if (dbManager.readAllCourses().isEmpty()) {
            System.out.println("📚 Creating sample courses...");
            
            // Course 1: Java Programming
            Course javaCourse = new Course(1001, "Java Programming", 
                "Learn Java from basics to advanced topics", 1);
            
            // Add lessons to Java course
            javaCourse.addLesson(new Lesson(1, "Introduction to Java", 
                "Java is a high-level, class-based, object-oriented programming language...\n\n" +
                "Key Features:\n• Simple and Easy to Learn\n• Object-Oriented\n• Platform Independent"));
            
            javaCourse.addLesson(new Lesson(2, "Variables and Data Types", 
                "Variables are containers for storing data values...\n\n" +
                "Primitive Data Types:\n• int - integer numbers\n• double - floating point numbers\n• boolean - true/false"));
            
            javaCourse.addLesson(new Lesson(3, "Control Structures", 
                "Control structures determine the flow of program execution...\n\n" +
                "If-Else Statement:\nif (condition) {\n    // code\n} else {\n    // code\n}"));
            
            // Course 2: Web Development
            Course webCourse = new Course(1002, "Web Development", 
                "Build modern web applications", 1);
            
            webCourse.addLesson(new Lesson(1, "HTML Basics", 
                "HTML is the standard markup language for Web pages..."));
            webCourse.addLesson(new Lesson(2, "CSS Styling", 
                "CSS is the language we use to style an HTML document..."));
            
            // Save courses
            dbManager.writeAllCourses(java.util.Arrays.asList(javaCourse, webCourse));
            System.out.println("✅ Sample courses created: Java Programming, Web Development");
        }
        
        // Create sample instructor if needed
        if (dbManager.readAllUsers().stream().noneMatch(u -> u.getRole().equals("instructor"))) {
            System.out.println("👨‍🏫 No instructor found - users can sign up as instructors");
        }
        
        // Create sample student if needed  
        if (dbManager.readAllUsers().stream().noneMatch(u -> u.getRole().equals("student"))) {
            System.out.println("👨‍🎓 No students found - users can sign up as students");
        }
        
        System.out.println("✅ Sample data ready!");
        System.out.println("\n📋 Test Instructions:");
        System.out.println("1. Use Login Frame to test existing users");
        System.out.println("2. Use Signup Frame to create new accounts");
        System.out.println("3. Test both Student and Instructor roles");
        System.out.println("4. Courses and lessons are pre-loaded for testing");
    }
}