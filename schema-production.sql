-- Nouvelle base MySQL vide uniquement : ne pas lancer sur la base existante.
-- Relire et sauvegarder les données avant toute évolution d'une base déjà utilisée.
CREATE TABLE restaurants (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 nom VARCHAR(255) NOT NULL, adresse VARCHAR(255) NOT NULL,
 code_postal VARCHAR(255) NOT NULL, ville VARCHAR(255) NOT NULL
);
CREATE TABLE fonctions (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 intitule VARCHAR(100) NOT NULL
);
CREATE TABLE collaborateurs (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 nom VARCHAR(255) NOT NULL, prenom VARCHAR(255) NOT NULL, email VARCHAR(255) NOT NULL,
 date_premiere_embauche DATE NOT NULL, administrateur BIT NOT NULL,
 mot_de_passe VARCHAR(255), INDEX idx_email (email)
);
CREATE TABLE affectations (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 collaborateur_id BIGINT NOT NULL, restaurant_id BIGINT NOT NULL, fonction_id BIGINT NOT NULL,
 debut DATE NOT NULL, fin DATE,
 CONSTRAINT fk_affectation_collaborateur FOREIGN KEY (collaborateur_id) REFERENCES collaborateurs(id),
 CONSTRAINT fk_affectation_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
 CONSTRAINT fk_affectation_fonction FOREIGN KEY (fonction_id) REFERENCES fonctions(id),
 CONSTRAINT dates_coherentes CHECK (fin IS NULL OR fin >= debut)
);
