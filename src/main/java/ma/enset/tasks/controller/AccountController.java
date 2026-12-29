package ma.enset.tasks.controller;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import ma.enset.tasks.entity.Profile;
import ma.enset.tasks.repository.ProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
/* Changer identifiant ou mot de passe : le mot de passe actuel est obligatoire. */
@RestController
public class AccountController {
    public record AccountRequest(@NotBlank String currentPassword,
                                 @NotNull @Pattern(regexp = "[A-Za-z0-9._-]{3,30}") String username,
                                 @NotNull @Pattern(regexp = "|.{8,64}") String newPassword) {}
    private final InMemoryUserDetailsManager users;
    private final PasswordEncoder encoder;
    private final ProfileRepository profiles;
    public AccountController(InMemoryUserDetailsManager users, PasswordEncoder encoder, ProfileRepository profiles) {
        this.users = users; this.encoder = encoder; this.profiles = profiles;
    }
    @PutMapping("/api/account")
    public synchronized Map<String, String> change(Authentication auth, @Valid @RequestBody AccountRequest r) {
        UserDetails old = users.loadUserByUsername(auth.getName());
        if (!encoder.matches(r.currentPassword(), old.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        String name = r.username();
        if (!name.equalsIgnoreCase(auth.getName()) && users.userExists(name))
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        String hash = r.newPassword().isEmpty() ? old.getPassword() : encoder.encode(r.newPassword());
        users.deleteUser(old.getUsername());
        users.createUser(User.withUsername(name).password(hash).authorities(old.getAuthorities()).build());
        if (!name.equals(auth.getName())) profiles.findById(auth.getName()).ifPresent(p -> {
            Profile copy = new Profile(name);
            copy.update(p.getFullName(), p.getEmail(), p.getPhone(), p.getCity());
            profiles.save(copy); profiles.delete(p);
        });
        return Map.of("name", name);
    }
}
