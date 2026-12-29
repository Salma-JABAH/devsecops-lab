package ma.enset.tasks;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
@SpringBootTest(properties = {"app.user-password=test-only-user", "app.admin-password=test-only-admin"})
@AutoConfigureMockMvc
class ProfileApiTest {
    @Autowired MockMvc mvc;
    @Test void modifieSonProfil() throws Exception {
        mvc.perform(put("/api/profile").with(user("u").roles("USER")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"fullName\":\"Test\",\"email\":\"t@example.com\",\"phone\":\"\",\"city\":\"\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("u"));
    }
    @Test void refuseUnEmailInvalide() throws Exception {
        mvc.perform(put("/api/profile").with(user("u").roles("USER")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"fullName\":\"\",\"email\":\"faux\",\"phone\":\"\",\"city\":\"\"}"))
            .andExpect(status().isBadRequest());
    }
}
