# Wacdo — séquence 3 : entités, relations et CRUD

Les restaurants, collaborateurs, fonctions et affectations disposent de listes, formulaires de création, modification et suppression. Les affectations relient un collaborateur à un restaurant et à une fonction, avec une date de début et une date de fin facultative.

## Tester immédiatement en local

Double-cliquer sur `tester-wacdo.cmd`, puis ouvrir http://127.0.0.1:8081/restaurants.

Ou, depuis PowerShell dans le dossier du projet :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Ce profil utilise H2 dans le dossier local `data/` (ignoré par Git), conserve les données entre les redémarrages et écoute seulement sur cet ordinateur. Il ne contacte pas Aiven. Arrêter le lancement avec Ctrl+C avant de relancer une deuxième instance.

Parcours de recette :

1. Créer un restaurant, par exemple « WacDo Nice » avec le code postal « 06000 ».
2. Créer une fonction, par exemple « Manager ».
3. Créer un collaborateur avec un email et une date d'embauche valides.
4. Créer une affectation avec les trois listes de choix ; laisser la fin vide.
5. Modifier chacun des quatre éléments et vérifier les valeurs dans les listes.
6. Essayer une date de fin antérieure au début : le formulaire doit afficher une erreur.
7. Essayer de supprimer un parent encore affecté : la suppression doit être refusée.
8. Supprimer l'affectation, puis les éléments devenus indépendants.

Les quatre repositories sont présents. Les relations sont `Affectation -> Collaborateur/Restaurant/Fonction` en `@ManyToOne`, et leurs collections inverses en `@OneToMany`. Les formulaires ne reçoivent pas les identifiants des entités à créer et n'exposent pas les droits administrateur ni les mots de passe. La suppression ne cascade pas vers l'historique.

## Vérifier avant le commit

```powershell
.\mvnw.cmd -B verify
git diff --check
git status --short
```

Tous les tests de contexte et d'intégration activent le profil `test`, avec une base H2 éphémère. Ils n'utilisent ni Aiven ni les données de démonstration. `SequenceTroisIntegrationTests` parcourt les quatre CRUD par HTTP, avec formulaires Thymeleaf, CSRF et vraies relations JPA. Les vérifications H2 ne remplacent pas une recette sur MySQL avant livraison finale.

Les changements restent non commités. Vérifier le diff avant `git add` ; le dossier `data/`, les logs et les fichiers de secrets sont exclus du dépôt.

## Lancer avec la configuration MySQL existante

La configuration actuelle utilise une base MySQL distante hébergée chez Aiven. Le service Windows `MySQL84` n'est donc pas nécessaire pour cette configuration. Le mot de passe est lu via `AIVEN_MYSQL_PASSWORD` : variable d'environnement ou propriété du fichier local `.wacdo-local.properties`, ignoré par Git et importé si présent. La valeur existante a été conservée dans ce fichier local. Sur un autre ordinateur, fournir ce secret séparément. Puis dans PowerShell :

```powershell
cd C:\Users\User\IdeaProjects\WacDo
.\mvnw.cmd spring-boot:run
```

Ouvrir http://localhost:8080/fonctions. Pour le devoir actuel, aucun identifiant ni mot de passe web n'est demandé. Aucun `server.address` n'est défini dans la configuration du projet : elle ne garantit donc pas une écoute limitée à `127.0.0.1`. Pour un lancement limité à cet ordinateur, utiliser `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.address=127.0.0.1"`. `SecurityConfig` conserve la protection CSRF des formulaires. L'authentification par collaborateur administrateur reste à réaliser pour le projet final.

La connexion MySQL conserve sa configuration dans `application.properties`, vers la base distante `defaultdb`. Le mot de passe MySQL vient de l'environnement et reste distinct de l'accès à la page web. Hibernate crée ou adapte la table `fonctions` grâce au mapping de l'entité et à `ddl-auto=update` (réglage de développement). Un démarrage avec cette configuration peut donc modifier le schéma de la base distante.

## Organisation

- `wacdo.entity.Fonction` : données, mapping JPA et validation.
  Lombok génère les getters (`@Getter`) et le constructeur vide (`@NoArgsConstructor`). Le setter de l'intitulé reste explicite pour retirer les espaces ; aucun setter d'identifiant n'est généré. La version de Lombok est gérée par le parent Spring Boot dans `pom.xml`.
- `wacdo.form.FonctionForm` : objet de formulaire (DTO), limité à l'intitulé, sans identifiant.
- `wacdo.validation.ReglesFonction` : limite, messages et nettoyage de l'intitulé partagés entre formulaire et entité.
- `wacdo.service.FonctionService` : lecture triée, création d'une nouvelle entité et validation avant l'enregistrement.
- `wacdo.repository.FonctionRepository` : accès aux données via Spring Data JPA.
- `wacdo.controller.FonctionController` : routes GET/POST, validation, modèle et redirection.
- `templates/fonctions.html` : page Thymeleaf, formulaire et liste.
- `wacdo.config.SecurityConfig` : accès local sans connexion, avec protection CSRF.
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

1. Ouvrir `/fonctions` directement.
2. Ajouter « Équipier polyvalent », puis « Manager ».
3. Actualiser : les fonctions restent enregistrées dans MySQL et sont triées par intitulé.
4. Montrer les fichiers dans l'ordre : entité → repository → contrôleur → vue.
5. Montrer `git log --oneline` et `git status`.

## Validation

Les tests d'intégration utilisent désormais la base H2 isolée du profil `test`. Ils vérifient l'enregistrement, l'affichage HTTP sans connexion, la présence du jeton CSRF et les contraintes de validation. Pour tester uniquement sans base, même locale : `.\mvnw.cmd "-Dtest=FonctionServiceTests,FonctionPageTests,SecurityConfigTests,RestaurantServiceTests,RestaurantPageTests" test`.

`SecurityConfigTests` vérifie sans MySQL, avec les filtres de sécurité réels, l'accès sans compte, le refus des POST sans jeton CSRF et leur acceptation avec un jeton valide.

`FonctionServiceTests` s'exécute sans MySQL (`.\mvnw.cmd -Dtest=FonctionServiceTests test`) : données invalides refusées sans enregistrement, limite de longueur, création avec identifiant neuf même si la requête fournit un `id`, et retour des erreurs au formulaire. Ces tests isolés ne chargent pas les filtres de sécurité.

Pour vérifier aussi le rendu du vrai template : `.\mvnw.cmd "-Dtest=FonctionServiceTests,FonctionPageTests" test`. Les 11 cas couvrent notamment la limite exacte, son dépassement, son interpolation dans le message et sa présence dans le HTML. Ils n'utilisent pas de base réelle et ne constituent pas un audit de sécurité.

## Limites

La séquence 3 couvre désormais les quatre entités, leurs relations et les opérations CRUD. La sécurité métier par comptes administrateurs (séquence 4), les recherches et fonctionnalités avancées, puis le déploiement final restent à réaliser. Les propriétés `administrateur` et `motDePasse` existent sur le collaborateur, mais ne sont pas exposées dans les formulaires de cette séquence. La connexion MySQL utilise actuellement le compte administrateur de la base distante ; un compte réservé à l'application avec des droits adaptés reste à prévoir.
