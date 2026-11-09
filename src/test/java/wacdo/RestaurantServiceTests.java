package wacdo;

import java.util.stream.Stream;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import wacdo.entity.Restaurant;
import wacdo.repository.RestaurantRepository;
import wacdo.service.RestaurantService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Validation réelle, repository simulé : aucune connexion à MySQL.
class RestaurantServiceTests {
    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final RestaurantRepository repository = mock(RestaurantRepository.class);
    private final RestaurantService service = new RestaurantService(repository, factory.getValidator());

    @AfterEach
    void fermerValidation() {
        factory.close();
    }

    static Stream<Arguments> donneesIncompletes() {
        return Stream.of(
            Arguments.of(null, "1 rue Exemple", "06000", "Nice"),
            Arguments.of("   ", "1 rue Exemple", "06000", "Nice"),
            Arguments.of("WacDo Nice", "", "06000", "Nice"),
            Arguments.of("WacDo Nice", "1 rue Exemple", "  ", "Nice"),
            Arguments.of("WacDo Nice", "1 rue Exemple", "06000", null)
        );
    }

    @ParameterizedTest
    @MethodSource("donneesIncompletes")
    void refuseLesDonneesIncompletesAvantToutEnregistrement(
            String nom, String adresse, String codePostal, String ville) {
        assertThrows(ConstraintViolationException.class,
            () -> service.creer(nom, adresse, codePostal, ville));
        verifyNoInteractions(repository);
    }

    @Test
    void creeUnRestaurantSansIdEtConserveLeZeroDuCodePostal() {
        when(repository.save(any(Restaurant.class))).thenAnswer(appel -> appel.getArgument(0));

        Restaurant resultat = service.creer("WacDo Nice", "1 rue Exemple", "06000", "Nice");

        var capture = ArgumentCaptor.forClass(Restaurant.class);
        verify(repository).save(capture.capture());
        Restaurant transmis = capture.getValue();
        assertNull(transmis.getId());
        assertEquals("WacDo Nice", transmis.getNom());
        assertEquals("1 rue Exemple", transmis.getAdresse());
        assertEquals("06000", transmis.getCodePostal());
        assertEquals("Nice", transmis.getVille());
        assertSame(transmis, resultat);
    }
}
