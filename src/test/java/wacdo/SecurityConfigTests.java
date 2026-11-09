package wacdo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import wacdo.config.SecurityConfig;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = SecurityConfigTests.TestConfig.class)
class SecurityConfigTests {
    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, TestController.class})
    static class TestConfig {}

    @RestController
    static class TestController {
        @GetMapping("/fonctions")
        String lire() { return "fonctions"; }
        @PostMapping("/fonctions")
        String enregistrer() { return "enregistre"; }
    }

    @Autowired WebApplicationContext context;
    MockMvc mvc;

    @BeforeEach
    void preparer() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void lectureSansMotDePasse() throws Exception {
        mvc.perform(get("/fonctions")).andExpect(status().isOk())
            .andExpect(header().doesNotExist("WWW-Authenticate"));
    }

    @Test
    void ecritureSansJetonRefusee() throws Exception {
        mvc.perform(post("/fonctions")).andExpect(status().isForbidden());
    }

    @Test
    void ecritureAvecJetonSansMotDePasse() throws Exception {
        mvc.perform(post("/fonctions").with(csrf())).andExpect(status().isOk());
    }
}
