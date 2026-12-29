package ma.enset.tasks.service;
import java.util.List;
import ma.enset.tasks.dto.TaskRequest;
import ma.enset.tasks.entity.Task;
import ma.enset.tasks.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
@Transactional
public class TaskService {
    private final TaskRepository repo;
    public TaskService(TaskRepository repo) { this.repo = repo; }
    public List<Task> all() { return repo.findAll(); }
    public Task get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    public Task create(TaskRequest r) { return repo.save(apply(new Task(), r)); }
    public Task update(Long id, TaskRequest r) { return apply(get(id), r); }
    public void delete(Long id) { repo.delete(get(id)); }
    private Task apply(Task t, TaskRequest r) { t.update(r.title(), r.description(), r.status()); t.classify(r.category(), r.priority()); return t; }
}
