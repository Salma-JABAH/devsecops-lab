package ma.enset.tasks.controller;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ma.enset.tasks.entity.Profile;
import ma.enset.tasks.repository.ProfileRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
/* Le nom d'utilisateur vient de la connexion : on ne peut pas modifier le profil d'un autre (pas d'IDOR). */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    public record ProfileRequest(@NotNull @Size(max = 80) String fullName,
                                 @NotNull @Email @Size(max = 120) String email,
                                 @NotNull @Pattern(regexp = "[0-9+ ]{0,20}") String phone,
                                 @NotNull @Size(max = 60) String city) {}
    private final ProfileRepository repo;
    public ProfileController(ProfileRepository repo) { this.repo = repo; }
    @GetMapping
    public Profile get(Authentication auth) {
        return repo.findById(auth.getName()).orElseGet(() -> new Profile(auth.getName()));
    }
    @PutMapping
    public Profile update(Authentication auth, @Valid @RequestBody ProfileRequest r) {
        Profile p = get(auth);
        p.update(r.fullName(), r.email(), r.phone(), r.city());
        return repo.save(p);
    }
}
