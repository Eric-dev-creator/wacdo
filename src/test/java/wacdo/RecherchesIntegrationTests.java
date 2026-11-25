package wacdo;

import java.time.LocalDate;
import java.util.*;
import java.net.http.HttpClient;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import wacdo.entity.*;
import wacdo.form.FiltreAffectation;
import wacdo.repository.*;
import wacdo.service.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RecherchesIntegrationTests {
    @LocalServerPort int port;
    @Autowired CollaborateurRepository collaborateurs;
    @Autowired RestaurantRepository restaurants;
    @Autowired FonctionRepository fonctions;
    @Autowired AffectationRepository affectations;
    @Autowired CollaborateurService serviceCollaborateurs;
    @Autowired RestaurantService serviceRestaurants;
    @Autowired AffectationService serviceAffectations;
    @Autowired PasswordEncoder encoder;
    HttpClient client;
    String marque;
    LocalDate date = LocalDate.now();
    Restaurant premier,second;
    Fonction poste;
    List<Collaborateur> personnes;
    @BeforeEach void preparer() throws Exception {
        ConnexionTest.preparer(collaborateurs,encoder);
        client=ConnexionTest.client(); ConnexionTest.connecter(client,port);
        marque="Temoin"+System.nanoTime();
        premier=serviceRestaurants.creer("100% " + marque,"1 rue Test","06000","Nice");
        second=serviceRestaurants.creer("100X " + marque,"2 rue Test","49000","Angers");
        poste=new Fonction(); poste.setIntitule("Manager "+marque); poste=fonctions.saveAndFlush(poste);
        personnes=new ArrayList<>();
        for (String prenom : List.of("Actif","Termine","Futur","Libre","Limite")) {
            personnes.add(serviceCollaborateurs.creer(marque,prenom,prenom+marque+"@example.test",date.minusYears(1)));
        }
        serviceAffectations.creer(personnes.get(0).getId(),premier.getId(),poste.getId(),date.minusDays(2),null);
        serviceAffectations.creer(personnes.get(1).getId(),premier.getId(),poste.getId(),date.minusDays(5),date.minusDays(1));
        serviceAffectations.creer(personnes.get(2).getId(),second.getId(),poste.getId(),date.plusDays(1),null);
        serviceAffectations.creer(personnes.get(4).getId(),premier.getId(),poste.getId(),date,date);
    }
    @AfterEach void nettoyer() {
        if(personnes==null) return;
        var ids=personnes.stream().map(Collaborateur::getId).toList();
        affectations.findAll().stream().filter(a->ids.contains(a.getCollaborateur().getId())).forEach(affectations::delete);
        collaborateurs.deleteAll(personnes); restaurants.deleteAll(List.of(premier,second)); fonctions.delete(poste);
    }
    @Test void rechercheCombineeInsensibleALaCasseEtCaracteresLitteraux() {
        assertEquals(List.of(premier.getId()),serviceRestaurants.rechercher("100%", "060", "nIcE").stream().map(Restaurant::getId).toList());
        assertTrue(serviceRestaurants.rechercher(marque,"49000","Nice").isEmpty());
        assertEquals(1,serviceCollaborateurs.rechercher(marque.toUpperCase(),"actif","example.test",false).size());
    }
    @Test void nonAffectesRespecteLesDatesEtInclutLesBornes() {
        var resultat=serviceCollaborateurs.rechercher(marque,"","",true).stream().map(Collaborateur::getPrenom).toList();
        assertEquals(Set.of("Termine","Futur","Libre"),new HashSet<>(resultat));
    }
    @Test void filtresAffectationsPeriodesEtDatesSontCombines() {
        var f=new FiltreAffectation(); f.setNom(marque); f.setPeriode("encours");
        assertEquals(2,serviceAffectations.rechercher(f).size());
        f.setDebutMin(date); f.setDebutMax(date); f.setFinMin(date); f.setFinMax(date);
        assertEquals("Limite",serviceAffectations.rechercher(f).getFirst().getCollaborateur().getPrenom());
        f=new FiltreAffectation(); f.setNom(marque); f.setVille("angers"); f.setPoste("manager"); f.setPeriode("futures");
        assertEquals(1,serviceAffectations.rechercher(f).size());
        f.setPeriode("passees"); assertTrue(serviceAffectations.rechercher(f).isEmpty());
    }
    @Test void fichesAffichentHistoriqueEtForcentLePerimetreDuChemin() throws Exception {
        var fiche=ConnexionTest.get(client,port,"/restaurants/"+premier.getId()+"?restaurantId="+second.getId());
        assertEquals(200,fiche.statusCode(),fiche.body());
        assertTrue(fiche.body().contains("Actif")); assertTrue(fiche.body().contains("Terminée"));
        assertFalse(fiche.body().contains("Futur "+marque));
        var actif=ConnexionTest.get(client,port,"/restaurants/"+premier.getId()+"?periode=encours");
        assertFalse(actif.body().contains("Termine "+marque));
        var collaborateur=ConnexionTest.get(client,port,"/collaborateurs/"+personnes.get(2).getId()+"?collaborateurId="+personnes.get(0).getId());
        assertEquals(200,collaborateur.statusCode()); assertTrue(collaborateur.body().contains("À venir"));
        assertTrue(collaborateur.body().contains("100X "+marque)); assertFalse(collaborateur.body().contains("100% "+marque));
    }
    @Test void rechercheHttpEtFormulaireAvecPreselection() throws Exception {
        var liste=ConnexionTest.get(client,port,"/collaborateurs?nom="+marque+"&nonAffectes=true");
        assertEquals(200,liste.statusCode()); assertTrue(liste.body().contains("Libre")); assertFalse(liste.body().contains(">Actif<"));
        long avant=affectations.count();
        var page=ConnexionTest.get(client,port,"/affectations?collaborateurId="+personnes.get(3).getId()+"&restaurantId="+premier.getId());
        assertEquals(200,page.statusCode(),page.body()); assertTrue(page.body().contains("selected=\"selected\""));
        assertEquals(avant,affectations.count());
    }
    @Test void erreursDeDatesEtAucunResultatRestentLisibles() throws Exception {
        var reponse=ConnexionTest.get(client,port,"/affectations?debutMin=2026-12-31&debutMax=2026-01-01");
        assertEquals(200,reponse.statusCode()); assertTrue(reponse.body().contains("chaque intervalle"));
        assertEquals(200,ConnexionTest.get(client,port,"/affectations?debutMin=invalide").statusCode());
        assertEquals(404,ConnexionTest.get(client,port,"/restaurants/9223372036854775807").statusCode());
        var vide=ConnexionTest.get(client,port,"/restaurants/"+premier.getId()+"?poste=Introuvable");
        assertEquals(200,vide.statusCode()); assertTrue(vide.body().contains("Aucune affectation"));
    }
}
