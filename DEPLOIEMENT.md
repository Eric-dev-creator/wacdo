# Déployer Wacdo

Le projet fonctionne en local. Ces fichiers préparent la publication, sans créer de service payant ni publier automatiquement les données existantes.

## 1. Préparer une base dédiée

Créer une base MySQL 8.4 vide et un compte réservé à Wacdo. Exécuter `schema-production.sql` avec le compte de préparation de la base. Ne pas exécuter ce script sur une base contenant déjà des tables. Pour reprendre une base existante, préparer une migration après sauvegarde et revue du schéma.

Le compte de l’application doit disposer uniquement des droits SELECT, INSERT, UPDATE et DELETE sur cette base. La création du schéma est une opération distincte. Utiliser une connexion TLS avec vérification du certificat pour la base distante, selon les instructions de l’hébergeur (par exemple `sslMode=VERIFY_IDENTITY` et la chaîne de confiance appropriée).

## 2. Variables externes

| Variable | Contenu |
|---|---|
| SPRING_PROFILES_ACTIVE | prod |
| WACDO_DATABASE_URL | URL JDBC MySQL de la base dédiée |
| WACDO_DATABASE_USERNAME | Compte applicatif de cette base |
| WACDO_DATABASE_PASSWORD | Mot de passe MySQL |
| WACDO_ADMIN_EMAIL | Email inédit du premier administrateur |
| WACDO_ADMIN_PASSWORD | Mot de passe initial de 12 caractères minimum, 72 octets UTF-8 maximum |
| PORT | Port fourni par l’hébergeur ; 8080 par défaut |

Créer un nouveau mot de passe pour la production. Le compte de démonstration local n’est pas transféré par la publication du code. Retirer les deux variables d’initialisation administrateur après la première création. Elles ne modifient jamais un administrateur déjà présent.

## 3. Construire et démarrer

Avant publication : `./mvnw.cmd -B verify` puis `docker build -t wacdo .`.

Injecter les variables depuis le gestionnaire de secrets de l’hébergeur. Le conteneur démarre en profil prod. Installer un frontal HTTPS ; la connexion en production nécessite HTTPS à cause des cookies sécurisés. L’hébergeur doit fournir les en-têtes de proxy de confiance et ne pas exposer directement le serveur d’application.

## 4. Option Render

Le fichier `render.yaml` décrit un service web Docker gratuit et son contrôle de santé. L’offre gratuite se met en veille après 15 minutes sans trafic et convient à une démonstration de formation. Depuis Render, relier le dépôt, examiner le tarif et choisir l’offre avant toute création. Renseigner les variables secrètes dans l’interface. Render ne crée pas ici de base MySQL : utiliser la base dédiée préparée à l’étape 1.

## 5. Recette après publication

1. Vérifier HTTPS et `/actuator/health` : statut UP, sans détails de la base.
2. Sans connexion, vérifier les redirections vers la page de connexion.
3. Se connecter comme administrateur et parcourir les quatre rubriques.
4. Tester recherches, filtres, fiches et affectations avec des données de recette.
5. Vérifier qu’un compte non autorisé est refusé, qu’une révocation retire l’accès et que la déconnexion fonctionne.
6. Retirer les variables d’initialisation, sauvegarder la base et prévoir la restauration.

Le dépôt ne publie ni `data/`, ni le fichier `.wacdo-local.properties`, ni les mots de passe. Les paramètres de production ne doivent pas être copiés dans Git.
