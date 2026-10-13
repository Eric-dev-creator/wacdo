# Wacdo — devoirs du mentor du 5 octobre 2026

Première fonctionnalité : afficher et ajouter les fonctions (postes des collaborateurs).

## Lancer

Ouvrir Docker Desktop, puis dans PowerShell :

```powershell
cd C:\Users\User\IdeaProjects\WacDo
.\demarrer-wacdo.ps1
```

Ouvrir http://localhost:8080/fonctions. Spring Security protège les pages : compte de développement `user`, mot de passe temporaire affiché au démarrage. Ce compte est provisoire ; l'authentification par collaborateur administrateur reste à réaliser pour le projet final.

Le secret MySQL reste dans `%LOCALAPPDATA%\Wacdo\mysql.env`, hors du dépôt. Le script le transmet via `WACDO_DB_PASSWORD`. `application.properties` configure la base `wacdo` sur le port 3306. Hibernate crée la table `fonctions` grâce à `@Entity` et `ddl-auto=update` (réglage de développement).

## Organisation

- `wacdo.entity.Fonction` : données, mapping JPA et validation.
- `wacdo.repository.FonctionRepository` : accès aux données via Spring Data JPA.
- `wacdo.controller.FonctionController` : routes GET/POST, validation, modèle et redirection.
- `templates/fonctions.html` : page Thymeleaf, formulaire, liste et déconnexion.
- `DemoApplication` : point d'entrée ; découvre les composants des sous-packages `wacdo`.

## Démonstration

1. Se connecter, ouvrir `/fonctions`.
2. Ajouter « Équipier polyvalent », puis « Manager ».
3. Actualiser : les fonctions restent enregistrées dans MySQL et sont triées par intitulé.
4. Montrer les fichiers dans l'ordre : entité → repository → contrôleur → vue.
5. Montrer `git log --oneline` et `git status`.

## Validation

Les tests d'intégration utilisent MySQL et vérifient l'enregistrement, l'affichage HTTP authentifié, la protection des accès anonymes, la présence du jeton CSRF et les contraintes de validation. Les données créées par le test sont supprimées après vérification.

## Limites

Le devoir actuel couvre les fonctions et leur ajout, pas l'application finale. La modification des fonctions, les collaborateurs, restaurants, affectations et comptes administrateurs métier restent à développer. Pas de couche service pour ce premier flux simple ; elle pourra porter les règles métier ultérieures.
