package ma.enset.tasks.controller;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
/* Le serveur donne le rôle : le navigateur ne le choisit jamais. */
@RestController
public class MeController {
    @GetMapping("/api/me")
    public Map<String, String> me(Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return Map.of("name", auth.getName(), "role", admin ? "ADMIN" : "USER");
    }
}
