package models;

import java.util.*;

public class Course {
    private int courseId;
    private String title;
    private String description;
    private int instructorId;
    private List<Lesson> lessons;
    private List<Integer> students;

    public Course() {
        lessons = new ArrayList<>();
        students = new ArrayList<>();
    }

    public Course(int courseId, String title, String description, int instructorId) {
        this.courseId = courseId;
        this.title = title;
        this.description = description;
        this.instructorId = instructorId;
        this.lessons = new ArrayList<>();
        this.students = new ArrayList<>();
    }

    public int getCourseId() {
        return courseId; 
    }
    public void setCourseId(int courseId) {
        this.courseId = courseId; 
    }

    public String getTitle() { 
        return title; 
    }
    public void setTitle(String title) {
        this.title = title; 
    }

    public String getDescription() { 
        return description; 
    }
    public void setDescription(String description) {
        this.description = description; 
    }

    public int getInstructorId() { 
        return instructorId; 
    }
    public void setInstructorId(int instructorId) {
        this.instructorId = instructorId;
    }

    // ✅ FIXED: Changed from List<Integer> to List<Lesson>
    public List<Lesson> getLessons() { 
        return lessons; 
    }
    public void setLessons(List<Lesson> lessons) {
        this.lessons = lessons; 
    }
    public void addLesson(Lesson lesson) {
        if (!lessons.contains(lesson)) 
            lessons.add(lesson);
    }

    public List<Integer> getStudents() { 
        return students; 
    }
    public void setStudents(List<Integer> students) { 
        this.students = students; 
    }
    public void addStudent(int studentId) {
        if (!students.contains(studentId)) 
            students.add(studentId);
    }
}