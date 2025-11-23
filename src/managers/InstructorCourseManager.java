package managers;

import models.Course;

import java.util.List;
import java.util.stream.Collectors;

public class InstructorCourseManager {

    private final JsonDatabaseManager db;

    public InstructorCourseManager(JsonDatabaseManager db) {
        this.db = db;
    }

    public void createCourse(String title, String description, int instructorId) {
        List<Course> courses = db.readAllCourses();
        int newId = courses.stream()
                .mapToInt(Course::getCourseId)
                .max().orElse(1000) + 1;

        Course c = new Course(newId, title, description, instructorId);
        courses.add(c);
        db.writeAllCourses(courses);
    }

    public void editCourse(int courseId, String newTitle, String newDesc) {
        List<Course> courses = db.readAllCourses();
        for (Course c : courses) {
            if (c.getCourseId() == courseId) {
                c.setTitle(newTitle);
                c.setDescription(newDesc);
                break;
            }
        }
        db.writeAllCourses(courses);
    }

    public void deleteCourse(int courseId) {
        List<Course> courses = db.readAllCourses();
        courses = courses.stream()
                .filter(c -> c.getCourseId() != courseId)
                .collect(Collectors.toList());
        
        db.writeAllCourses(courses);
    }

    public List<Integer> viewEnrolledStudents(int courseId) {
        List<Course> courses = db.readAllCourses();
        for (Course c : courses) {
            if (c.getCourseId() == courseId) {
                return c.getStudents();
            }
        }
        return List.of();
    }

    public List<Course> loadAllCourses() {
        return db.readAllCourses();
    }
}