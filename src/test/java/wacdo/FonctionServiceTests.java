package wacdo;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.view.InternalResourceView;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import wacdo.controller.FonctionController;
import wacdo.entity.Fonction;
import wacdo.repository.FonctionRepository;
import wacdo.service.FonctionService;
import static wacdo.validation.ReglesFonction.INTITULE_MAX;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Tests isolés : aucune connexion MySQL et aucune donnée réelle modifiée.
class FonctionServiceTests {
    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final FonctionRepository repository = mock(FonctionRepository.class);
    private final FonctionService service = new FonctionService(repository, factory.getValidator());

    @AfterEach void fermerValidator() { factory.close(); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void refuseUneCreationVideMemeSansControleur(String intitule) {
        assertThrows(ConstraintViolationException.class, () -> service.creer(intitule));
        verifyNoInteractions(repository);
    }

    @Test void refuseUnIntituleTropLong() {
        var erreur = assertThrows(ConstraintViolationException.class,
            () -> service.creer("a".repeat(INTITULE_MAX + 1)));
        assertTrue(erreur.getConstraintViolations().stream().anyMatch(v ->
            v.getMessage().equals("L'intitulé ne doit pas dépasser " + INTITULE_MAX + " caractères.")));
        verifyNoInteractions(repository);
    }

    @Test void accepteLaLimiteEtRetireLesEspaces() {
        service.creer("  " + "a".repeat(INTITULE_MAX) + "  ");
        var capture = ArgumentCaptor.forClass(Fonction.class);
        verify(repository).save(capture.capture());
        assertEquals("a".repeat(INTITULE_MAX), capture.getValue().getIntitule());
        assertNull(capture.getValue().getId());
    }

    @Test void unIdentifiantAjouteALaRequeteNeDevientPasCeluiDeLEntite() throws Exception {
        try (var validator = new LocalValidatorFactoryBean()) {
            validator.afterPropertiesSet();
            var mvc = MockMvcBuilders.standaloneSetup(new FonctionController(service))
                .setValidator(validator).build();
            mvc.perform(post("/fonctions").param("intitule", "  Manager  ").param("id", "42"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fonctions"))
                .andExpect(flash().attribute("message", "La fonction a été enregistrée."));
            var capture = ArgumentCaptor.forClass(Fonction.class);
            verify(repository).save(capture.capture());
            assertNull(capture.getValue().getId());
            assertEquals("Manager", capture.getValue().getIntitule());
        }
    }

    @Test void leFormulaireInvalideReafficheLErreurSansEnregistrer() throws Exception {
        try (var validator = new LocalValidatorFactoryBean()) {
            validator.afterPropertiesSet();
            var mvc = MockMvcBuilders.standaloneSetup(new FonctionController(service))
                .setValidator(validator)
                .setViewResolvers((name, locale) -> new InternalResourceView("/templates/" + name + ".html"))
                .build();
            mvc.perform(post("/fonctions").param("intitule", "   "))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("fonction", "intitule"));
            verify(repository, never()).save(any());
        }
    }
}
