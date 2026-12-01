package wacdo;

import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import wacdo.controller.CollaborateurController;
import wacdo.entity.Collaborateur;
import wacdo.form.CollaborateurForm;
import wacdo.service.CollaborateurService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CollaborateurPageTests {
    private final CollaborateurService service = mock(CollaborateurService.class);
    private final LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    private MockMvc mvc;

    @BeforeEach void preparer() {
        validator.afterPropertiesSet();
        var templates = new ClassLoaderTemplateResolver();
        templates.setPrefix("templates/");
        templates.setSuffix(".html");
        templates.setCharacterEncoding("UTF-8");
        var moteur = new SpringTemplateEngine();
        moteur.setTemplateResolver(templates);
        var vues = new ThymeleafViewResolver();
        vues.setTemplateEngine(moteur);
        vues.setCharacterEncoding("UTF-8");
        mvc = MockMvcBuilders.standaloneSetup(new CollaborateurController(service))
            .setValidator(validator).setViewResolvers(vues).build();
    }

    @AfterEach void fermer() { validator.close(); }

    @ParameterizedTest
    @ValueSource(strings = {"invalide", "eric@exemple", "@exemple.fr", "eric@@exemple.fr", "er ic@exemple.fr", "eric@", ""})
    void refuseLeMauvaisFormatMemeSiLeNavigateurEstContourne(String email) throws Exception {
        String html = mvc.perform(post("/collaborateurs")
                .param("nom", "Test").param("prenom", "Alex").param("email", email)
                .param("datePremiereEmbauche", "2026-01-01"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors("collaborateurForm", "email"))
            .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("type=\"email\""));
        assertTrue(html.contains("pattern=\""));
        assertTrue(html.contains("nom@domaine.fr"));
        verify(service, never()).creer(any(), any(), any(), any());

        // Même contrainte côté entité pour un appel ne passant pas par le formulaire.
        var entite = new Collaborateur();
        entite.setEmail(email);
        assertFalse(validator.validateProperty(entite, "email").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"alex@example.test", "prenom.nom+formation@exemple.fr", "ERIC@EXEMPLE.FR"})
    void accepteLesAdressesValides(String email) throws Exception {
        var formulaire = new CollaborateurForm();
        formulaire.setEmail(email);
        assertTrue(validator.validateProperty(formulaire, "email").isEmpty());
        mvc.perform(post("/collaborateurs").param("nom", "Test").param("prenom", "Alex")
                .param("email", email).param("datePremiereEmbauche", "2026-01-01"))
            .andExpect(redirectedUrl("/collaborateurs"));
        verify(service).creer("Test", "Alex", email, LocalDate.of(2026, 1, 1));
    }

    @Test void leFiltreEmailAccepteUneRecherchePartielle() throws Exception {
        mvc.perform(get("/collaborateurs").param("email", "@exemple"))
            .andExpect(status().isOk());
        verify(service).rechercher("", "", "@exemple", false);
    }
}
