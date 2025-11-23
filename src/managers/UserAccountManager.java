package managers;

import com.google.gson.*;
import models.*;
import utils.SecurityUtils;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class UserAccountManager {

    private final Path usersPath;
    private final Gson gson;

    public UserAccountManager(String usersFilePath) {
        this.usersPath = Paths.get(usersFilePath);
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        ensureFile();
    }

    private void ensureFile() {
        try {
            if (!Files.exists(usersPath.getParent()))
                Files.createDirectories(usersPath.getParent());
            if (!Files.exists(usersPath))
                Files.write(usersPath, "[]".getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Unable to prepare users file", e);
        }
    }

    public List<User> loadAllUsers() {
        try (Reader reader = Files.newBufferedReader(usersPath)) {

            JsonArray arr = JsonParser.parseReader(reader).getAsJsonArray();
            List<User> users = new ArrayList<>();

            for (JsonElement el : arr) {
                JsonObject obj = el.getAsJsonObject();
                String role = obj.get("role").getAsString();

                if (role.equals("student")) {
                    users.add(gson.fromJson(obj, Student.class));
                } else if (role.equals("instructor")) {
                    users.add(gson.fromJson(obj, Instructor.class));
                }
            }
            return users;

        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void saveAllUsers(List<User> users) {
        try (Writer writer = Files.newBufferedWriter(usersPath)) {

            JsonArray arr = new JsonArray();
            for (User u : users) {
                arr.add(gson.toJsonTree(u));
            }

            gson.toJson(arr, writer);

        } catch (IOException e) {
            throw new RuntimeException("Unable to save users", e);
        }
    }

    private int generateUserId(List<User> users) {
        int max = 1000;
        for (User u : users) {
            if (u.getUserId() > max)
                max = u.getUserId();
        }
        return max + 1;
    }

    public boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public boolean emailExists(String email) {
        return loadAllUsers().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    public boolean signup(String username, String email, String password, String role) {

        if (username == null || username.trim().isEmpty()) return false;
        if (!isValidEmail(email)) return false;
        if (password.length() < 4) return false;
        if (!(role.equals("student") || role.equals("instructor"))) return false;
        if (emailExists(email)) return false;

        List<User> users = loadAllUsers();
        int newId = generateUserId(users);

        String hash = SecurityUtils.hashPassword(password);

        User newUser;

        if (role.equals("student"))
            newUser = new Student(newId, username, email, hash);
        else
            newUser = new Instructor(newId, username, email, hash);

        users.add(newUser);
        saveAllUsers(users);

        return true;
    }

    public User login(String email, String password) {

        String hash = SecurityUtils.hashPassword(password);
        List<User> users = loadAllUsers();

        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) &&
                u.getPasswordHash().equals(hash)) {

                return u instanceof Student ? (Student) u :
                       u instanceof Instructor ? (Instructor) u :
                       u;
            }
        }

        return null;
    }

    public void printAllUsers() {
        for (User u : loadAllUsers()) {
            System.out.println(u.getUsername() + " (" + u.getRole() + ")");
        }
    }
}