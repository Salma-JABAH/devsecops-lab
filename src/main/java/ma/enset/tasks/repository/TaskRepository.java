package ma.enset.tasks.repository;
import ma.enset.tasks.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TaskRepository extends JpaRepository<Task, Long> {}
