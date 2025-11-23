package managers;

import models.Course;
import models.Lesson;
import models.Student;
import models.User;

import java.util.*;
import java.util.stream.Collectors;

public class StudentFeaturesManager {

    private final JsonDatabaseManager db;
                    
    public StudentFeaturesManager(JsonDatabaseManager db) {
        this.db = db;
    }

   
    public List<Course> browseCourses() {
        return db.readAllCourses();
    }

    
    public List<Course> getAvailableCourses(int studentId) {
        List<Course> all = db.readAllCourses();
        Student st = db.readAllStudents()
                .stream()
                .filter(s -> s.getUserId() == studentId)
                .findFirst()
                .orElse(null);

        if (st == null) return all;

        Set<Integer> enrolled = new HashSet<>(st.getEnrolledCourses());

        List<Course> available = new ArrayList<>();
        for (Course c : all) {
            if (!enrolled.contains(c.getCourseId())) {
                available.add(c);
            }
        }
        return available;
    }

   
    public boolean enrollInCourse(int studentId, int courseId) {
        return db.enrollStudent(studentId, courseId);
    }

   
    public List<Lesson> getLessons(int courseId) {
        return db.readAllCourses()
                .stream()
                .filter(c -> c.getCourseId() == courseId)
                .findFirst()
                .map(Course::getLessons)
                .orElse(new ArrayList<>());
    }

    
    public boolean completeLesson(int studentId, int courseId, int lessonId) {
        return db.saveLessonProgress(studentId, courseId, lessonId);
    }

    public Object getEnrolledCourses(int studentId) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}