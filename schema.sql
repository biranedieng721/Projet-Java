-- ============================================
-- Script de création de la base de données
-- Projet : Gestion de cultures agricoles
-- ============================================

CREATE DATABASE IF NOT EXISTS projet_cultures;
USE projet_cultures;

-- Table des parcs (regroupent plusieurs cultures)
CREATE TABLE IF NOT EXISTS parcs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL
);

-- Table des cultures (héritage à table unique : Cereale / Legume / Verger)
CREATE TABLE IF NOT EXISTS cultures (
    id INT AUTO_INCREMENT PRIMARY KEY,
    parc_id INT NOT NULL,
    nom VARCHAR(100) NOT NULL,
    surface DOUBLE NOT NULL,
    rendement_hectare DOUBLE NOT NULL DEFAULT 0,
    type VARCHAR(20) NOT NULL,              -- 'CEREALE', 'LEGUME' ou 'VERGER'

    -- Spécifique à Legume
    recolte_manuelle BOOLEAN DEFAULT NULL,

    -- Spécifique à Verger
    nombre_arbres INT DEFAULT NULL,
    rendement_par_arbre DOUBLE DEFAULT NULL,

    FOREIGN KEY (parc_id) REFERENCES parcs(id) ON DELETE CASCADE,
    CHECK (type IN ('CEREALE', 'LEGUME', 'VERGER'))
);

-- Exemple de données de test (facultatif, correspond au main() actuel)
INSERT INTO parcs (nom) VALUES ('Parc principal');

INSERT INTO cultures (parc_id, nom, surface, rendement_hectare, type, recolte_manuelle, nombre_arbres, rendement_par_arbre)
VALUES
(1, 'Ble', 11, 9.5, 'CEREALE', NULL, NULL, NULL),
(1, 'Tomate', 4, 28, 'LEGUME', TRUE, NULL, NULL),
(1, 'Carotte', 4, 21, 'LEGUME', FALSE, NULL, NULL),
(1, 'cocotier', 6, 0, 'VERGER', NULL, 300, 0.25);
