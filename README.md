# Wacdo — séquences 3 et 4

Application Spring Boot de gestion des restaurants, collaborateurs, fonctions et affectations.

## Réalisé

- Quatre entités JPA, relations, listes, création, modification et suppression.
- Validation des formulaires et refus des suppressions qui feraient perdre l’historique.
- Email public au format `nom@domaine.extension` : `type="email"` et `pattern` côté navigateur, `@Email` côté formulaire Java et entité. Ce contrôle ne prouve pas l'existence de la boîte mail. Le filtre de recherche par email conserve les recherches partielles.
- Lien de vérification cartographique de l'adresse des restaurants en création, modification et sur la fiche. Dans le formulaire, le lien suit la saisie et reste inactif si l'adresse est incomplète. Aucune recherche externe n'est lancée avant le clic ; le clic ouvre Google Maps dans un nouvel onglet. Un second lien donne accès à la Base Adresse Nationale. Aucun statut « adresse certifiée » n'est enregistré.
- Connexion par email et mot de passe pour les collaborateurs administrateurs.
- Mots de passe hachés avec BCrypt, formulaires protégés par CSRF, déconnexion par POST.
- Écran « Droits d’accès » dans la liste des collaborateurs : activer un compte, définir ou renouveler son mot de passe, retirer son accès.
- Les droits sont relus à chaque requête protégée : un compte révoqué perd aussi l’accès dans ses sessions existantes.
- Le compte connecté ne peut pas modifier ses propres droits sur cet écran. Un administrateur ne peut pas être supprimé ou changer d’email sans désactivation préalable. Les doublons d’email sont refusés à la saisie ; les anciens doublons éventuels sont refusés à la connexion.

## Tester en local

Double-cliquer sur `tester-wacdo.cmd`, ou exécuter `./lancer-wacdo.ps1` dans PowerShell.

Au premier lancement, choisir une adresse email non encore attribuée et un mot de passe (12 caractères minimum, 72 octets UTF-8 maximum). L’application crée le premier administrateur seulement si aucun administrateur n’existe. Le script masque la saisie et transmet le secret au processus par son environnement, sans le sauvegarder dans un fichier. Aux lancements suivants, laisser l’adresse vide et se connecter avec le compte existant.

Ouvrir http://127.0.0.1:8081/login. Le profil `demo` utilise la base H2 locale persistante `data/wacdo-demo` et ne contacte pas Aiven. Ne pas lancer une seconde instance sur le même port ou la même base.

Si la politique PowerShell bloque le script, lancer directement Maven après avoir fourni `WACDO_ADMIN_EMAIL` et `WACDO_ADMIN_PASSWORD` dans l’environnement du processus. Aucune modification de politique n’est nécessaire au fonctionnement de l’application.

```powershell
./mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Sans ces variables et sans administrateur existant, l’application démarre mais aucun accès n’est accordé. Il n’existe aucun mot de passe par défaut. Un compte administrateur existant n’est jamais réinitialisé par les variables de démarrage. Supprimer ces variables une fois l’initialisation effectuée.

## Recette de la séquence 4

1. Sans connexion, ouvrir `/restaurants` : redirection vers `/login`.
2. Essayer un mot de passe incorrect : message générique, aucun accès.
3. Se connecter avec le premier administrateur et parcourir les quatre rubriques.
4. Créer un collaborateur, ouvrir « Droits d’accès », activer son accès et définir un mot de passe.
5. Dans un autre navigateur ou une fenêtre privée, se connecter avec ce nouveau compte.
6. Depuis le premier compte, retirer son accès : la seconde session ne peut plus consulter les pages protégées.
7. Se déconnecter : les pages protégées demandent à nouveau une connexion.
8. Vérifier les erreurs : mot de passe trop court, email déjà utilisé, suppression d’un administrateur.

## Tests automatisés

```powershell
./mvnw.cmd -B verify
```

Les tests utilisent le profil `test` et une base H2 éphémère, distincte de `data/` et d’Aiven. Le parcours HTTP complet des quatre CRUD est conservé et passe désormais par une vraie connexion. Les tests de sécurité couvrent les accès anonymes, identifiants incorrects, comptes non administrateurs, connexion, déconnexion, CSRF, hachage et révocation de sessions.

## Architecture de l’exercice

- `config/SecurityConfig` : règles d’accès et formulaire de connexion.
- `service/CompteService` : chargement du collaborateur pour Spring Security et gestion des droits.
- `config/PremierAdministrateur` : initialisation explicite du premier compte.
- `controller/CompteController` et `form/CompteForm` : écran de gestion des accès.
- `templates/login.html` et `templates/compte.html` : vues Thymeleaf.
- Les autres contrôleurs passent par les services, les repositories Spring Data JPA et les entités.

Références : [formulaire de connexion Spring Security](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/form.html), [UserDetailsService](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/user-details-service.html).

## MySQL et suite du projet

La configuration MySQL existante reste dans `application.properties`. Le mot de passe provient de `AIVEN_MYSQL_PASSWORD` ou du fichier local `.wacdo-local.properties` ignoré par Git. Le lancement sans profil `demo` peut contacter Aiven et modifier le schéma via `ddl-auto=update` : il est réservé à une recette MySQL préparée séparément. Les tests H2 ne remplacent pas cette recette.

Les recherches, filtres, collaborateurs non affectés, fiches détaillées et historiques sont maintenant disponibles. La configuration de production, le conteneur et le modèle Render sont préparés ; la publication demande un hébergement et une base dédiés. Le contrôle continu du blog est un exercice distinct : ce dépôt couvre le projet principal Wacdo. La soutenance exige aussi de comprendre et de modifier le code.


## Fonctionnalités avancées — séquence 5

- Restaurants : recherche combinée par nom, code postal et ville ; clic sur le nom pour ouvrir la fiche.
- Collaborateurs : filtres par nom, prénom et email ; bouton des non affectés ; clic sur le nom pour ouvrir la fiche.
- Affectations : filtres combinés par poste, nom/prénom, ville, période et intervalles de début et de fin.
- Fiches : historique filtrable, état des affectations et accès direct à la modification ou à une nouvelle affectation avec présélection.
- Une affectation est en cours si son début est atteint et si sa fin est absente ou non dépassée. Le dernier jour est inclus. Un collaborateur avec uniquement des postes terminés ou futurs apparaît parmi les non affectés aujourd’hui.
- Les recherches ignorent la casse et les espaces aux extrémités. Les caractères % et _ sont recherchés littéralement. Les intervalles incohérents ou les dates incorrectes produisent un message et aucun résultat.

## Préparer la production — séquence 6

Le `Dockerfile` crée une application Java 21 exécutée par un utilisateur non privilégié. Le profil `prod` exige une configuration externe de la base, valide son schéma sans le modifier et utilise des cookies de session réservés à HTTPS. `/actuator/health` expose uniquement l’état de santé. Les détails et les autres endpoints de supervision ne sont pas publics.

Consulter `DEPLOIEMENT-RENDER.md` pour publier sur Render avec PostgreSQL 17 et les deux ressources Free. Le profil `prod,render` initialise la nouvelle base puis valide son schéma. La base gratuite expire après 30 jours. `DEPLOIEMENT.md` conserve le parcours MySQL avec `schema-production.sql`, destiné uniquement à une nouvelle base vide. Aucun secret ni donnée locale ne doit être publié ; ces scripts ne migrent pas la base Aiven existante.


## Contrôle continu et préparation de soutenance

Le contrôle continu distinct du blog est réalisé dans `C:\Users\User\IdeaProjects\BlogFormation` (port 8084). Il comprend SQLite, SQL direct puis JPA, auteurs, commentaires, tags, inscription, rôles, API de lecture et JaCoCo. Ses 11 tests ont réussi le 25 novembre 2026. WacDo conserve ses 44 tests réussis et sa recette MySQL de 12 tests.

Les séquences 3, 4 et 5 ont été déclarées réalisées sur Coursenia le 25 novembre : la progression affichée du workshop est de 81 %. Le déploiement public reste à terminer ; la séquence 6 et la séquence 7 facultative ne sont pas déclarées terminées. La validation de progression n’est pas une validation de présence à une séance de mentorat.

Le dépôt distant de WacDo est https://github.com/Eric-dev-creator/wacdo, branche main. Le déploiement Render reste distinct de la publication du code : il nécessite la connexion à Render, la configuration de la base et la vérification de l’adresse publique. Le support d’entraînement au jury est livré dans les outputs du chat de formation.
