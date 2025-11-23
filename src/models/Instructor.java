package models;

import java.util.*;

public class Instructor extends User {
    private List<Integer> createdCourses;

    public Instructor() {
        this.role = "instructor";
        this.createdCourses = new ArrayList<>();
    }

    public Instructor(int userId, String username, String email, String passwordHash) {
        super(userId, "instructor", username, email, passwordHash);
        this.createdCourses = new ArrayList<>();
    }

    public List<Integer> getCreatedCourses() { return createdCourses; }
    public void setCreatedCourses(List<Integer> createdCourses) { this.createdCourses = createdCourses; }

    public void addCourse(int courseId) {
        if (!createdCourses.contains(courseId))
            createdCourses.add(courseId);
    }
}