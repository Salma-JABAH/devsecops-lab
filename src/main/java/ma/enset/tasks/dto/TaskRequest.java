package ma.enset.tasks.dto;
import jakarta.validation.constraints.*;
import ma.enset.tasks.entity.Task;
/* DTO : le client ne peut pas choisir l'id (protection contre le mass assignment). */
public record TaskRequest(@NotBlank @Size(max = 100) String title,
                          @Size(max = 500) String description,
                          @NotNull Task.Status status,
                          Task.Category category, Task.Priority priority) {}
