package ma.enset.tasks.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/", "/index.html", "/app.js", "/style.css", "/zellige.svg", "/error").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/tasks/**").hasRole("ADMIN")
                .requestMatchers("/api/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().denyAll())
            // Pas de "WWW-Authenticate" : le navigateur ne garde jamais les identifiants, donc pas de CSRF.
            .httpBasic(b -> b.authenticationEntryPoint((req, res, ex) -> res.setStatus(401)))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(c -> c.disable()) // API sans session ni cookie
            .headers(h -> h.contentSecurityPolicy(p -> p.policyDirectives(
                "default-src 'self'; frame-ancestors 'none'; form-action 'self'")));
        return http.build();
    }
    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }
    @Bean
    InMemoryUserDetailsManager users(PasswordEncoder enc,
                             @Value("${app.user-password}") String userPwd,
                             @Value("${app.admin-password}") String adminPwd) {
        if (userPwd.length() < 8 || adminPwd.length() < 8)
            throw new IllegalStateException("Mot de passe : 8 caractères minimum");
        return new InMemoryUserDetailsManager(
            User.withUsername("user").password(enc.encode(userPwd)).roles("USER").build(),
            User.withUsername("admin").password(enc.encode(adminPwd)).roles("ADMIN").build());
    }
}
