package wacdo;

import java.util.List;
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
import wacdo.controller.RestaurantController;
import wacdo.entity.Restaurant;
import wacdo.service.RestaurantService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Vrai template et validation, service simulé : aucune base réelle utilisée.
class RestaurantPageTests {
    private final RestaurantService service = mock(RestaurantService.class);
    private final LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    private MockMvc mvc;

    @BeforeEach void preparer() {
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
        mvc = MockMvcBuilders.standaloneSetup(new RestaurantController(service))
            .setValidator(validator).setViewResolvers(views).build();
    }

    @AfterEach void fermer() { validator.close(); }

    @Test void afficheLeFormulaireEtLaListeEnEchappantLeHtml() throws Exception {
        Restaurant restaurant = new Restaurant();
        restaurant.setNom("WacDo <Nice>");
        restaurant.setCodePostal("06000");
        when(service.rechercher("", "", "")).thenReturn(List.of(restaurant));
        String html = mvc.perform(get("/restaurants"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("action=\"/restaurants\""));
        for (String champ : List.of("nom", "adresse", "codePostal", "ville")) {
            assertTrue(html.contains("name=\"" + champ + "\""));
        }
        assertTrue(html.contains("WacDo &lt;Nice&gt;"));
        assertTrue(html.contains("06000"));
    }

    @Test void unPostValideAppelleLeServicePuisRedirige() throws Exception {
        mvc.perform(post("/restaurants")
                .param("nom", "WacDo Nice").param("adresse", "1 rue Exemple")
                .param("codePostal", "06000").param("ville", "Nice").param("id", "42"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/restaurants"))
            .andExpect(flash().attribute("message", "Le restaurant a été enregistré."));
        verify(service).creer("WacDo Nice", "1 rue Exemple", "06000", "Nice");
        verifyNoMoreInteractions(service);
    }

    @Test void lienDeCartePrepareAvecAdresseCompleteEnEdition() throws Exception {
        Restaurant restaurant = new Restaurant();
        restaurant.setNom("WacDo Nice");
        restaurant.setAdresse("1 rue de l'Église & du Port");
        restaurant.setCodePostal("06000");
        restaurant.setVille("Nice");
        when(service.trouver(1L)).thenReturn(restaurant);
        String html = mvc.perform(get("/restaurants/1/modifier"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("https://www.google.com/maps/search/?api=1&amp;query="));
        assertTrue(html.contains("%26"), "Le caractère & de l'adresse doit être encodé dans l'URL.");
        assertTrue(html.contains("noopener noreferrer"));
        assertTrue(html.contains("/verification-adresse.js"));
        assertTrue(html.contains("https://adresse.data.gouv.fr/"));
        verify(service, never()).creer(any(), any(), any(), any());
    }

    @Test void unNomVideReafficheLeFormulaireEtConserveLesAutresChamps() throws Exception {
        String html = mvc.perform(post("/restaurants")
                .param("nom", "   ").param("adresse", "1 rue Exemple")
                .param("codePostal", "06000").param("ville", "Nice"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors("restaurantForm", "nom"))
            .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("Le nom du restaurant est obligatoire."));
        assertTrue(html.contains("value=\"06000\""));
        verify(service, never()).creer(any(), any(), any(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"nom", "adresse", "codePostal", "ville"})
    void refuseUnChampDepassantLaTailleDeLaColonne(String champ) throws Exception {
        var requete = post("/restaurants");
        for (String nomChamp : List.of("nom", "adresse", "codePostal", "ville")) {
            requete.param(nomChamp, nomChamp.equals(champ) ? "a".repeat(256) : "valeur");
        }
        mvc.perform(requete).andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors("restaurantForm", champ));
        verify(service, never()).creer(any(), any(), any(), any());
    }
}
