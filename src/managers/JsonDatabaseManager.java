package managers;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import models.Course;
import models.Student;
import models.User;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class JsonDatabaseManager {

    private final String dataDir = "data/";
    private final String usersFile = dataDir + "users.json";
    private final String coursesFile = dataDir + "courses.json";
    private final Gson gson;

    public JsonDatabaseManager() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        ensureFilesExist();
    }

    private void ensureFilesExist() {
        try {
            if (!Files.exists(Paths.get(dataDir))) {
                Files.createDirectories(Paths.get(dataDir));
            }
            if (!Files.exists(Paths.get(usersFile))) {
                Files.write(Paths.get(usersFile), "[]".getBytes());
            }
            if (!Files.exists(Paths.get(coursesFile))) {
                Files.write(Paths.get(coursesFile), "[]".getBytes());
            }
        } catch (IOException e) { 
            System.err.println("Error ensuring JSON files exist: " + e.getMessage());
        }
    }

    public List<User> readAllUsers() {
        try (Reader reader = new FileReader(usersFile)) {
            Type userListType = new TypeToken<List<User>>(){}.getType();
            List<User> list = gson.fromJson(reader, userListType);
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) { 
            return new ArrayList<>(); 
        }
    }

    public List<Student> readAllStudents() {
        return readAllUsers().stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .collect(Collectors.toList());
    }

    public void writeAllUsers(List<User> users) {
        try (Writer writer = new FileWriter(usersFile)) {
            gson.toJson(users, writer);
        } catch (IOException e) { 
            System.err.println("CRITICAL WRITE ERROR: Failed to save users: " + e.getMessage());
        }
    }

    public List<Course> readAllCourses() {
        try (Reader reader = new FileReader(coursesFile)) {
            Type t = new TypeToken<List<Course>>(){}.getType();
            List<Course> list = gson.fromJson(reader, t);
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) { 
            return new ArrayList<>(); 
        }
    }

    public void writeAllCourses(List<Course> courses) {
        try (Writer writer = new FileWriter(coursesFile)) {
            gson.toJson(courses, writer);
        } catch (IOException e) { 
            System.err.println("CRITICAL WRITE ERROR: Failed to save courses: " + e.getMessage());
        }
    }

    public boolean isUserIdUnique(int id) {
        return readAllUsers().stream().noneMatch(u -> u.getUserId() == id);
    }

    public boolean isCourseIdUnique(int id) {
        return readAllCourses().stream().noneMatch(c -> c.getCourseId() == id);
    }

    public boolean enrollStudent(int studentId, int courseId) {
        List<User> users = readAllUsers(); 
        List<Course> courses = readAllCourses();

        User user = users.stream().filter(u -> u.getUserId() == studentId).findFirst().orElse(null);
        Course cr = courses.stream().filter(c -> c.getCourseId() == courseId).findFirst().orElse(null);

        if (!(user instanceof Student st) || cr == null) return false;
        if (st.getEnrolledCourses().contains(courseId)) return false; 

        st.getEnrolledCourses().add(courseId);
        // REMOVED: Progress initialization - will be handled by lesson completion
        
        cr.getStudents().add(studentId);

        writeAllUsers(users);
        writeAllCourses(courses);
        return true;
    }

    public boolean saveLessonProgress(int studentId, int courseId, int lessonId) {
        List<User> users = readAllUsers(); 
        User user = users.stream().filter(u -> u.getUserId() == studentId).findFirst().orElse(null);

        if (!(user instanceof Student st)) return false;

        // Use the Student's method to add completed lesson
        // This will be implemented when we fix the Student class
        Map<Integer, List<Integer>> progress = st.getProgress();
        List<Integer> completedLessons = progress.getOrDefault(courseId, new ArrayList<>());
        
        if (!completedLessons.contains(lessonId)) {
            completedLessons.add(lessonId);
            progress.put(courseId, completedLessons);
        }

        writeAllUsers(users);
        return true;
    }
    
    // Helper method to check if student has completed a lesson
    public boolean hasStudentCompletedLesson(int studentId, int courseId, int lessonId) {
        List<User> users = readAllUsers();
        User user = users.stream().filter(u -> u.getUserId() == studentId).findFirst().orElse(null);
        
        if (!(user instanceof Student st)) return false;
        
        Map<Integer, List<Integer>> progress = st.getProgress();
        List<Integer> completedLessons = progress.get(courseId);
        
        return completedLessons != null && completedLessons.contains(lessonId);
    }
    
    // Helper method to get student's progress in a course
    public int getStudentCourseProgress(int studentId, int courseId) {
        List<User> users = readAllUsers();
        User user = users.stream().filter(u -> u.getUserId() == studentId).findFirst().orElse(null);
        
        if (!(user instanceof Student st)) return 0;
        
        Map<Integer, List<Integer>> progress = st.getProgress();
        List<Integer> completedLessons = progress.get(courseId);
        
        return completedLessons != null ? completedLessons.size() : 0;
    }
}