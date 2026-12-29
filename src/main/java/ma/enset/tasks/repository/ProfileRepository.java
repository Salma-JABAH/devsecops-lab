package ma.enset.tasks.repository;
import ma.enset.tasks.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProfileRepository extends JpaRepository<Profile, String> {}
