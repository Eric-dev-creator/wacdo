package wacdo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import wacdo.controller.FonctionController;
import wacdo.entity.Fonction;
import wacdo.repository.FonctionRepository;
import wacdo.service.FonctionService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static wacdo.validation.ReglesFonction.INTITULE_MAX;

// Rendu du vrai template HTML sans base réelle ni filtres d'authentification.
class FonctionPageTests {
    private final LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    private final FonctionRepository repository = mock(FonctionRepository.class);
    private MockMvc mvc;

    @BeforeEach void preparerPage() {
        validator.afterPropertiesSet();
        var templates = new ClassLoaderTemplateResolver();
        templates.setPrefix("templates/");
        templates.setSuffix(".html");
        templates.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templates);
        var views = new ThymeleafViewResolver();
        views.setTemplateEngine(engine);
        views.setCharacterEncoding("UTF-8");
        mvc = MockMvcBuilders.standaloneSetup(new FonctionController(new FonctionService(repository, validator)))
            .setValidator(validator).setViewResolvers(views).build();
    }

    @AfterEach void fermer() { validator.close(); }

    @Test void leHtmlAfficheLaLimiteCourante() throws Exception {
        var html = mvc.perform(get("/fonctions"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("maxlength=\"" + INTITULE_MAX + "\""));
        verify(repository).findAll(org.springframework.data.domain.Sort.by("intitule").ascending());
        verifyNoMoreInteractions(repository);
    }

    @Test void uneRequeteTropLongueAfficheLaBonneLimiteSansEnregistrement() throws Exception {
        var html = mvc.perform(post("/fonctions").param("intitule", "a".repeat(INTITULE_MAX + 1)))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors("fonction", "intitule"))
            .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("maxlength=\"" + INTITULE_MAX + "\""));
        assertTrue(html.contains("ne doit pas dépasser " + INTITULE_MAX + " caractères."));
        verify(repository, never()).save(any());
    }

    @Test void laLimiteExacteEstAccepteeParLeFormulaire() throws Exception {
        mvc.perform(post("/fonctions").param("intitule", "  " + "a".repeat(INTITULE_MAX) + "  "))
            .andExpect(status().is3xxRedirection());
        verify(repository).save(any(Fonction.class));
        // Le POST réussi redirige : il n'a pas besoin de relire la liste lui-même.
        verifyNoMoreInteractions(repository);
    }
}
