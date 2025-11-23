package models;

public class Lesson {
    private int lessonId;
    private String title;
    private String content;
    private String[] resources; // Optional resources array

    // Default constructor (required for JSON serialization)
    public Lesson() {
    }

    // Constructor with parameters
    public Lesson(int lessonId, String title, String content) {
        this.lessonId = lessonId;
        this.title = title;
        this.content = content;
        this.resources = new String[0]; // Initialize empty resources array
    }

    // Full constructor
    public Lesson(int lessonId, String title, String content, String[] resources) {
        this.lessonId = lessonId;
        this.title = title;
        this.content = content;
        this.resources = resources != null ? resources : new String[0];
    }

    // Getters and setters
    public int getLessonId() {
        return lessonId;
    }

    public void setLessonId(int lessonId) {
        this.lessonId = lessonId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String[] getResources() {
        return resources != null ? resources : new String[0];
    }

    public void setResources(String[] resources) {
        this.resources = resources != null ? resources : new String[0];
    }

    // Helper method to add a resource
    public void addResource(String resource) {
        if (resource != null && !resource.trim().isEmpty()) {
            String[] newResources = new String[resources.length + 1];
            System.arraycopy(resources, 0, newResources, 0, resources.length);
            newResources[resources.length] = resource;
            this.resources = newResources;
        }
    }

    // Helper method to check if lesson has resources
    public boolean hasResources() {
        return resources != null && resources.length > 0;
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "lessonId=" + lessonId +
                ", title='" + title + '\'' +
                ", content='" + (content != null ? content.substring(0, Math.min(50, content.length())) + "..." : "null") + '\'' +
                ", resourcesCount=" + (resources != null ? resources.length : 0) +
                '}';
    }

    // Equals and hashCode for proper comparison
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Lesson lesson = (Lesson) o;
        return lessonId == lesson.lessonId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(lessonId);
    }
}