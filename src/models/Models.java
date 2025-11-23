/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package models;

import managers.InstructorCourseManager;
import managers.JsonDatabaseManager;
import ui.InstructorDashboardFrame;




public class Models {

   
    public static void main(String[] args) {
      // Initialize database manager
        JsonDatabaseManager db = new JsonDatabaseManager();

        // Initialize instructor course manager
        InstructorCourseManager courseManager = new InstructorCourseManager(db);

        int instructorId = 1; // Test instructor

        // Launch GUI
        javax.swing.SwingUtilities.invokeLater(() -> {
            InstructorDashboardFrame frame = new InstructorDashboardFrame(courseManager, instructorId);
            frame.setVisible(true);
        });
    }
    
}
