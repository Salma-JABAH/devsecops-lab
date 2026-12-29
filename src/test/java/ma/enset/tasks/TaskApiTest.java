package ma.enset.tasks;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
@SpringBootTest(properties = {"app.user-password=test-only-user", "app.admin-password=test-only-admin"})
@AutoConfigureMockMvc
class TaskApiTest {
    @Autowired MockMvc mvc;
    @Test void refuseSansConnexion() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
    }
    @Test void creeUneTache() throws Exception {
        mvc.perform(post("/api/tasks").with(user("u").roles("USER")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"Scanner\",\"status\":\"TODO\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.title").value("Scanner"));
    }
    @Test void refuseUnTitreVide() throws Exception {
        mvc.perform(post("/api/tasks").with(user("u").roles("USER")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"\",\"status\":\"TODO\"}")).andExpect(status().isBadRequest());
    }
    @Test void userNePeutPasSupprimer() throws Exception {
        mvc.perform(delete("/api/tasks/1").with(user("u").roles("USER"))).andExpect(status().isForbidden());
    }
    @Test void tacheInconnue() throws Exception {
        mvc.perform(get("/api/tasks/999").with(user("u").roles("USER"))).andExpect(status().isNotFound());
    }
}
