# Wacdo — devoirs du mentor du 5 octobre 2026

Première fonctionnalité : afficher et ajouter les fonctions (postes des collaborateurs).

## Lancer

Vérifier que le service Windows `MySQL84` est démarré et que la base `wacdo` existe, puis dans PowerShell :

```powershell
cd C:\Users\User\IdeaProjects\WacDo
.\demarrer-wacdo.ps1
```

Ouvrir http://localhost:8080/fonctions. Spring Security protège les pages : compte de développement `user`, mot de passe temporaire affiché au démarrage. Ce compte est provisoire ; l'authentification par collaborateur administrateur reste à réaliser pour le projet final.

Le script demande le mot de passe MySQL avec une saisie masquée et le transmet au processus Java via `WACDO_DB_PASSWORD`. Il ne lit plus l'ancien secret Docker. `application.properties` configure la base `wacdo` sur le port 3306. Hibernate crée la table `fonctions` grâce à `@Entity` et `ddl-auto=update` (réglage de développement).

## Organisation

- `wacdo.entity.Fonction` : données, mapping JPA et validation.
  Lombok génère les getters (`@Getter`) et le constructeur vide (`@NoArgsConstructor`). Le setter de l'intitulé reste explicite pour retirer les espaces ; aucun setter d'identifiant n'est généré. La version de Lombok est gérée par le parent Spring Boot dans `pom.xml`.
- `wacdo.form.FonctionForm` : objet de formulaire (DTO), limité à l'intitulé, sans identifiant.
- `wacdo.validation.ReglesFonction` : limite, messages et nettoyage de l'intitulé partagés entre formulaire et entité.
- `wacdo.service.FonctionService` : lecture triée, création d'une nouvelle entité et validation avant l'enregistrement.
- `wacdo.repository.FonctionRepository` : accès aux données via Spring Data JPA.
- `wacdo.controller.FonctionController` : routes GET/POST, validation, modèle et redirection.
- `templates/fonctions.html` : page Thymeleaf, formulaire, liste et déconnexion.
- `DemoApplication` : point d'entrée ; découvre les composants des sous-packages `wacdo`.

Pour l'ajout : formulaire → contrôleur → service → repository → MySQL.
Pour l'affichage : MySQL → repository → service → contrôleur → tableau HTML.
Le service ne remplace pas l'authentification, les autorisations ou la protection CSRF.

## Une règle à un seul endroit (DRY)

Pour changer la longueur autorisée, modifier `INTITULE_MAX` dans `ReglesFonction.java`, puis recompiler et redémarrer. La valeur actuelle reste 100. L'entité et le DTO reprennent cette constante dans `@Size` ; le message utilise `{max}`. Le contrôleur transmet la valeur à Thymeleaf pour produire `maxlength`, à l'affichage initial comme après une erreur. Le nettoyage des espaces est également partagé.

Le mapping `@Column` utilise la même valeur, mais cela ne remplace pas une migration d'une base existante. Une réduction de colonne doit notamment tenir compte des données déjà enregistrées. Aucune migration ni modification de données n'a été effectuée pour cette centralisation.

La validation reste présente aux deux frontières : formulaire pour afficher les erreurs à l'utilisateur, service pour refuser des données incorrectes même s'il est appelé autrement. Partager une règle n'impose pas de supprimer un contrôle utile.

## Efficacité du parcours actuel

La liste est demandée triée au repository dans une transaction en lecture seule ; elle n'est pas retriée en Java. Un POST valide appelle une seule fois l'enregistrement et redirige vers le GET, sans charger la liste avant la redirection. Les tests isolés vérifient ces appels au repository, pas le nombre exact de requêtes SQL. Aucun gain de temps n'a été mesuré sur MySQL. Si la liste devient volumineuse, mesurer les requêtes et envisager la pagination avant d'ajouter un cache.

## Reprendre les explications du début

1. Partir du besoin : créer un poste et le retrouver dans la liste.
2. Distinguer l'objet Java en mémoire de la ligne enregistrée dans MySQL (`new`, setter, `save`).
3. Lire `Fonction.java` : champs, identifiant, annotations JPA et méthodes générées par Lombok.
4. Suivre l'ajout : HTML → DTO → contrôleur → service → repository → base.
5. Suivre l'affichage : base → repository → service → Model du contrôleur → boucle Thymeleaf.
6. Retrouver la règle partagée et distinguer validation des données, authentification et autorisation.

À chaque étape : montrer le fichier, expliquer une petite portion, puis faire une manipulation. La démonstration avec MySQL doit être refaite après redémarrage pour utiliser les derniers changements.

## Démonstration

1. Se connecter, ouvrir `/fonctions`.
2. Ajouter « Équipier polyvalent », puis « Manager ».
3. Actualiser : les fonctions restent enregistrées dans MySQL et sont triées par intitulé.
4. Montrer les fichiers dans l'ordre : entité → repository → contrôleur → vue.
5. Montrer `git log --oneline` et `git status`.

## Validation

Les tests d'intégration utilisent MySQL et vérifient l'enregistrement, l'affichage HTTP authentifié, la protection des accès anonymes, la présence du jeton CSRF et les contraintes de validation. Les données créées par le test sont supprimées après vérification.

`FonctionServiceTests` s'exécute sans MySQL (`.\mvnw.cmd -Dtest=FonctionServiceTests test`) : données invalides refusées sans enregistrement, limite de longueur, création avec identifiant neuf même si la requête fournit un `id`, et retour des erreurs au formulaire. Ces tests isolés ne chargent pas les filtres de sécurité.

Pour vérifier aussi le rendu du vrai template : `.\mvnw.cmd "-Dtest=FonctionServiceTests,FonctionPageTests" test`. Les 11 cas couvrent notamment la limite exacte, son dépassement, son interpolation dans le message et sa présence dans le HTML. Ils n'utilisent pas de base réelle et ne constituent pas un audit de sécurité.

## Limites

Le devoir actuel couvre les fonctions et leur ajout, pas l'application finale. La modification des fonctions, les collaborateurs, restaurants, affectations et comptes administrateurs métier restent à développer. La connexion MySQL utilise encore `root` pour la formation ; un compte réservé à l'application reste à prévoir.
