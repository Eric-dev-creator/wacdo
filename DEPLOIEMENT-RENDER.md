# Publication de WacDo sur Render

Le Blueprint `render.yaml` cree un serveur web Docker et une base PostgreSQL 17
dans la region Frankfurt, tous deux sur l'offre Free. Il ne transfere aucune
donnee de la demonstration locale ni de l'ancienne base MySQL Aiven.

## Publication

1. Dans Render, connecter GitHub en limitant l'installation au depot
   `Eric-dev-creator/wacdo`.
2. Choisir New > Blueprint et ce depot, branche `main`.
3. Verifier que les deux ressources sont Free puis fournir
   `WACDO_ADMIN_EMAIL`, adresse du premier administrateur.
4. Render genere `WACDO_ADMIN_PASSWORD` et les identifiants PostgreSQL.
   Conserver le mot de passe administrateur dans son gestionnaire de secrets.
5. Attendre un deploiement reussi et controler l'URL HTTPS ainsi que
   `/actuator/health`, qui doit repondre UP sans details internes.
6. Se connecter et verifier restaurants, collaborateurs, fonctions, affectations,
   recherches et deconnexion. Retirer ensuite les deux variables d'initialisation
   administrateur dans Render ; les comptes existants restent en base.

## Reglages

Les profils `prod,render` activent les cookies securises et la configuration
PostgreSQL. Les variables de connexion proviennent de la base Render via le
reseau prive avec TLS obligatoire (`sslmode=require`, mode recommande par Render
pour ses certificats internes autosignes). Les acces externes a la base sont
bloques par `ipAllowList: []`.
La structure initiale est creee de facon additive par `schema-postgresql.sql`,
puis Hibernate la valide. Les redemarrages conservent les tables et leurs donnees.
Une modification future de structure necessitera une migration versionnee et
une sauvegarde prealable ; ce script initial ne transforme pas une base MySQL.

Le pool est limite a cinq connexions et la JVM reserve au maximum 60 % de la
memoire du conteneur pour le tas Java. Le profil `prod` seul reste disponible
pour MySQL avec les instructions de `DEPLOIEMENT.md`.

## Limites de la demonstration gratuite

Render met le serveur web en veille apres 15 minutes sans trafic ; le premier
chargement peut prendre environ une minute. La base PostgreSQL gratuite expire
30 jours apres sa creation : sauvegarder les donnees et choisir une solution
durable avant cette echeance. Le disque du serveur web est ephemere ; aucune
donnee metier n'y est stockee. Ne pas ajouter d'option payante sans decision.

References : https://render.com/docs/free et https://render.com/docs/blueprint-spec
