package models;

import java.util.*;

public class Student extends User {
    private List<Integer> enrolledCourses;
    private Map<Integer, List<Integer>> progress; // CHANGED: courseId -> list of completed lesson IDs

    public Student() {
        this.role = "student";
        this.enrolledCourses = new ArrayList<>();
        this.progress = new HashMap<>();
    }

    public Student(int userId, String username, String email, String passwordHash) {
        super(userId, "student", username, email, passwordHash);
        this.enrolledCourses = new ArrayList<>();
        this.progress = new HashMap<>();
    }
    
    public void addCompletedLesson(int courseId, int lessonId) {
        // This now works because progress is Map<Integer, List<Integer>>
        progress.computeIfAbsent(courseId, k -> new ArrayList<>()).add(lessonId);
    }
    
    public List<Integer> getEnrolledCourses() { return enrolledCourses; }
    public void setEnrolledCourses(List<Integer> enrolledCourses) { this.enrolledCourses = enrolledCourses; }

    // CHANGED: Return type updated to match the new progress structure
    public Map<Integer, List<Integer>> getProgress() { return progress; }
    public void setProgress(Map<Integer, List<Integer>> progress) { this.progress = progress; }

    public void enrollCourse(int courseId) {
        if (!enrolledCourses.contains(courseId)) enrolledCourses.add(courseId);
    }

    // REMOVED: setCourseProgress method since we're tracking individual lessons now
    // public void setCourseProgress(int courseId, int value) {
    //     progress.put(courseId, value);
    // }
    
    // NEW: Helper method to check if a lesson is completed
    public boolean hasCompletedLesson(int courseId, int lessonId) {
        List<Integer> completedLessons = progress.get(courseId);
        return completedLessons != null && completedLessons.contains(lessonId);
    }
    
    // NEW: Get number of completed lessons in a course
    public int getCompletedLessonCount(int courseId) {
        List<Integer> completedLessons = progress.get(courseId);
        return completedLessons != null ? completedLessons.size() : 0;
    }
}