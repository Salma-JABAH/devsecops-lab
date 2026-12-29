package ma.enset.tasks.entity;
import jakarta.persistence.*;
@Entity
public class Task {
    public enum Status { TODO, DOING, DONE }
    public enum Category { DEV, SAST, SCA, SECRETS, PIPELINE, DOCKER }
    public enum Priority { LOW, MEDIUM, HIGH }
    @Enumerated(EnumType.STRING) private Category category = Category.DEV;
    @Enumerated(EnumType.STRING) private Priority priority = Priority.MEDIUM;
    public Category getCategory() { return category; }
    public Priority getPriority() { return priority; }
    @Column(updatable = false) private java.time.Instant createdAt = java.time.Instant.now();
    public java.time.Instant getCreatedAt() { return createdAt; }
    public void classify(Category category, Priority priority) {
        if (category != null) this.category = category;
        if (priority != null) this.priority = priority;
    }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 100) private String title;
    @Column(length = 500) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Status getStatus() { return status; }
    public void update(String title, String description, Status status) {
        this.title = title; this.description = description; this.status = status;
    }
}
