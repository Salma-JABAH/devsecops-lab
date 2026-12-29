package ma.enset.tasks;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
@SpringBootTest(properties = {"app.user-password=test-only-user", "app.admin-password=test-only-admin"})
@AutoConfigureMockMvc
class MeApiTest {
    @Autowired MockMvc mvc;
    @Test void donneLeRole() throws Exception {
        mvc.perform(get("/api/me").with(user("a").roles("ADMIN"))).andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
