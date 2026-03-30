-- =============================================================================
-- GESTSTOCK - SCRIPT D'ANALYSE ET D'INITIALISATION DE LA BASE DE DONNÉES
-- Base de données : PostgreSQL
-- Version : 1.0
-- Auteur : GestStock Team
-- Date : 2026-03-24
-- =============================================================================
--
-- CE SCRIPT CONTIENT :
--   1. Création de l'utilisateur PostgreSQL dédié (avec droits minimaux)
--   2. Création de la base de données
--   3. Création des tables avec contraintes et commentaires pédagogiques
--   4. Création des index pour optimiser les performances
--   5. Insertion des données initiales (utilisateur admin + données de démo)
--   6. Quelques requêtes SQL d'analyse utiles (reporting, statistiques)
--
-- =============================================================================
-- COMMENT EXÉCUTER CE SCRIPT :
--   psql -U postgres -f database.sql
--   OU depuis pgAdmin : Ouvrez le fichier et cliquez sur "Execute"
-- =============================================================================


-- =============================================================================
-- SECTION 1 : UTILISATEUR POSTGRESQL DÉDIÉ
-- =============================================================================
-- Bonne pratique de sécurité : ne jamais connecter l'application avec
-- l'utilisateur "postgres" (super-utilisateur). Créer un utilisateur avec
-- uniquement les droits nécessaires (principe du moindre privilège).
-- =============================================================================

-- Suppression de l'utilisateur s'il existe déjà (pour permettre la ré-exécution)
DROP USER IF EXISTS geststock_user;

-- Création de l'utilisateur dédié à l'application
-- IMPORTANT : Changer le mot de passe en production !
CREATE USER geststock_user WITH
    PASSWORD 'geststock_pass'   -- Mot de passe (à changer en prod !)
    NOSUPERUSER                 -- Pas de droits super-utilisateur
    NOCREATEDB                  -- Ne peut pas créer de nouvelles bases
    NOCREATEROLE                -- Ne peut pas créer de nouveaux rôles
    LOGIN;                      -- Peut se connecter à PostgreSQL

COMMENT ON ROLE geststock_user IS 'Utilisateur applicatif GestStock - droits limités aux tables de geststock';


-- =============================================================================
-- SECTION 2 : CRÉATION DE LA BASE DE DONNÉES
-- =============================================================================

-- Suppression de la base si elle existe (ATTENTION : détruit toutes les données !)
-- Décommentez ces lignes UNIQUEMENT si vous voulez repartir de zéro.
-- DROP DATABASE IF EXISTS geststock;

-- Création de la base de données avec encodage UTF-8 et locale française
CREATE DATABASE geststock
    WITH
    OWNER = geststock_user          -- L'utilisateur applicatif est propriétaire
    ENCODING = 'UTF8'               -- Encodage Unicode (support des accents)
    LC_COLLATE = 'fr_FR.UTF-8'     -- Tri alphabétique français
    LC_CTYPE = 'fr_FR.UTF-8'       -- Classification des caractères français
    TEMPLATE = template0            -- Template propre sans objets système
    CONNECTION LIMIT = 50;          -- Maximum 50 connexions simultanées

COMMENT ON DATABASE geststock IS 'Base de données de l''application GestStock - Gestion de Stock';

-- Se connecter à la nouvelle base de données
\connect geststock;

-- Accorder tous les droits sur le schéma public à l'utilisateur applicatif
GRANT ALL PRIVILEGES ON DATABASE geststock TO geststock_user;
GRANT ALL PRIVILEGES ON SCHEMA public TO geststock_user;

-- Accorder les droits futurs (tables créées par Hibernate)
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL PRIVILEGES ON TABLES TO geststock_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL PRIVILEGES ON SEQUENCES TO geststock_user;


-- =============================================================================
-- SECTION 3 : CRÉATION DES TABLES
-- =============================================================================
-- Note : L'ordre de création respecte les dépendances (FK).
-- Les tables référencées doivent être créées avant celles qui les référencent.
-- Hibernate peut créer ces tables automatiquement (ddl-auto=create/update),
-- ce script sert de documentation et de référence.
-- =============================================================================


-- -----------------------------------------------------------------------------
-- TABLE : utilisateurs
-- -----------------------------------------------------------------------------
-- Stocke les comptes utilisateurs de l'application.
-- Le mot de passe est TOUJOURS stocké sous forme de hash BCrypt,
-- jamais en clair. Format BCrypt : $2a$10$<22 chars sel><31 chars hash>
-- -----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS utilisateurs (
    -- Clé primaire : BIGSERIAL génère automatiquement des entiers croissants
    -- (équivalent de AUTO_INCREMENT en MySQL)
    id          BIGSERIAL           PRIMARY KEY,

    -- Nom d'utilisateur unique pour la connexion
    username    VARCHAR(50)         NOT NULL UNIQUE,

    -- Hash BCrypt du mot de passe (jamais le mot de passe en clair !)
    -- Un hash BCrypt fait toujours 60 caractères
    password    VARCHAR(255)        NOT NULL,

    -- Prénom et nom complet pour l'affichage dans l'interface
    nom_complet VARCHAR(150),

    -- Rôle de l'utilisateur : ROLE_ADMIN ou ROLE_GESTIONNAIRE
    -- Le préfixe ROLE_ est obligatoire pour Spring Security
    role        VARCHAR(30)         NOT NULL DEFAULT 'ROLE_GESTIONNAIRE',

    -- Flag de désactivation du compte (false = compte bloqué)
    actif       BOOLEAN             NOT NULL DEFAULT TRUE,

    -- Horodatage de création (géré automatiquement par PostgreSQL)
    created_at  TIMESTAMP           DEFAULT CURRENT_TIMESTAMP
);

-- Commentaires sur la table et ses colonnes (bonne pratique pour la documentation)
COMMENT ON TABLE utilisateurs IS 'Comptes utilisateurs de l''application GestStock';
COMMENT ON COLUMN utilisateurs.password IS 'Hash BCrypt du mot de passe - JAMAIS en clair';
COMMENT ON COLUMN utilisateurs.role IS 'Valeurs possibles : ROLE_ADMIN, ROLE_GESTIONNAIRE, ROLE_LECTEUR';


-- -----------------------------------------------------------------------------
-- TABLE : categories
-- -----------------------------------------------------------------------------
-- Regroupe les produits par famille logique.
-- Relation 1-N avec la table produits (une catégorie → plusieurs produits).
-- -----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS categories (
    id          BIGSERIAL           PRIMARY KEY,
    nom         VARCHAR(100)        NOT NULL UNIQUE,
    description VARCHAR(500),
    created_at  TIMESTAMP           DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE categories IS 'Catégories de produits (Électronique, Mobilier, etc.)';
COMMENT ON COLUMN categories.nom IS 'Nom unique de la catégorie';


-- -----------------------------------------------------------------------------
-- TABLE : fournisseurs
-- -----------------------------------------------------------------------------
-- Contient les informations des fournisseurs qui approvisionnent les produits.
-- -----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS fournisseurs (
    id          BIGSERIAL           PRIMARY KEY,
    nom         VARCHAR(150)        NOT NULL UNIQUE,
    email       VARCHAR(200)        UNIQUE,     -- Nullable : peut ne pas avoir d'email
    telephone   VARCHAR(20),
    adresse     VARCHAR(500),
    created_at  TIMESTAMP           DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE fournisseurs IS 'Fournisseurs de produits';
COMMENT ON COLUMN fournisseurs.email IS 'Email unique par fournisseur (contrainte UNIQUE)';


-- -----------------------------------------------------------------------------
-- TABLE : produits
-- -----------------------------------------------------------------------------
-- Table centrale de l'application. Contient le catalogue des produits.
--
-- Clés étrangères :
--   - categorie_id → categories(id) : un produit appartient à une catégorie
--   - fournisseur_id → fournisseurs(id) : un produit est fourni par un fournisseur
--
-- La quantite_stock est mise à jour automatiquement par l'application
-- lors de chaque mouvement de stock (via ProduitService.mettreAJourStock).
-- -----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS produits (
    id              BIGSERIAL           PRIMARY KEY,

    nom             VARCHAR(200)        NOT NULL,

    -- Référence unique (SKU, code produit). Sert à identifier le produit
    -- de façon non ambiguë indépendamment de son nom.
    reference       VARCHAR(100)        NOT NULL UNIQUE,

    description     VARCHAR(1000),

    -- NUMERIC(12, 2) : 12 chiffres au total, dont 2 après la virgule
    -- Préféré à FLOAT/DOUBLE pour les montants monétaires (évite les erreurs d'arrondi)
    prix_unitaire   NUMERIC(12, 2)      NOT NULL CHECK (prix_unitaire > 0),

    -- Quantité actuellement disponible en stock (jamais négative)
    quantite_stock  INTEGER             NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),

    -- Seuil en dessous duquel une alerte est déclenchée
    seuil_alerte    INTEGER             NOT NULL DEFAULT 5 CHECK (seuil_alerte >= 0),

    -- Unité de mesure : pièce, kg, litre, boîte, etc.
    unite           VARCHAR(50)         DEFAULT 'pièce',

    -- Clé étrangère vers categories
    -- ON DELETE SET NULL : si la catégorie est supprimée, le produit reste
    -- mais son champ categorie_id devient NULL
    categorie_id    BIGINT              REFERENCES categories(id) ON DELETE SET NULL,

    -- Clé étrangère vers fournisseurs
    -- ON DELETE SET NULL : si le fournisseur est supprimé, le produit reste
    fournisseur_id  BIGINT              REFERENCES fournisseurs(id) ON DELETE SET NULL,

    created_at      TIMESTAMP           DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP           DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE produits IS 'Catalogue des produits avec leur stock courant';
COMMENT ON COLUMN produits.quantite_stock IS 'Mis à jour automatiquement à chaque mouvement de stock';
COMMENT ON COLUMN produits.seuil_alerte IS 'Alerte déclenchée si quantite_stock <= seuil_alerte';
COMMENT ON COLUMN produits.prix_unitaire IS 'Prix en FCFA - NUMERIC pour éviter les erreurs d''arrondi';


-- -----------------------------------------------------------------------------
-- TABLE : mouvements_stock
-- -----------------------------------------------------------------------------
-- Journal de toutes les entrées et sorties de stock.
-- Cette table est en APPEND ONLY (ajout uniquement, pas de modification).
-- Elle constitue l'historique complet des mouvements.
--
-- Type de mouvement (type) :
--   - ENTREE : livraison, retour fournisseur, ajout correctionnel
--   - SORTIE : vente, consommation, perte, transfert
-- -----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS mouvements_stock (
    id                      BIGSERIAL       PRIMARY KEY,

    -- Produit concerné par le mouvement
    -- ON DELETE CASCADE : si le produit est supprimé, ses mouvements le sont aussi
    produit_id              BIGINT          NOT NULL REFERENCES produits(id) ON DELETE CASCADE,

    -- Type : 'ENTREE' ou 'SORTIE' (valeur stockée en VARCHAR pour la lisibilité)
    type                    VARCHAR(10)     NOT NULL CHECK (type IN ('ENTREE', 'SORTIE')),

    -- Quantité (toujours positive, le type détermine l'effet +/-)
    quantite                INTEGER         NOT NULL CHECK (quantite > 0),

    -- Date et heure exacte du mouvement (avec fuseau horaire)
    date_mouvement          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Raison / justification du mouvement (traçabilité)
    motif                   VARCHAR(500),

    -- Login de l'utilisateur qui a effectué le mouvement (traçabilité)
    utilisateur_createur    VARCHAR(100)
);

COMMENT ON TABLE mouvements_stock IS 'Journal de traçabilité des entrées et sorties de stock (APPEND ONLY)';
COMMENT ON COLUMN mouvements_stock.type IS 'ENTREE = ajout au stock, SORTIE = retrait du stock';
COMMENT ON COLUMN mouvements_stock.quantite IS 'Toujours positif - le type (ENTREE/SORTIE) détermine l''effet';


-- =============================================================================
-- SECTION 4 : INDEX POUR LES PERFORMANCES
-- =============================================================================
-- Les index accélèrent les requêtes SELECT sur les colonnes fréquemment filtrées.
-- Contrepartie : ils ralentissent légèrement les INSERT/UPDATE/DELETE.
-- À créer sur les colonnes utilisées dans les clauses WHERE, JOIN, ORDER BY.
-- =============================================================================

-- Index sur le nom d'utilisateur (recherche à la connexion)
CREATE INDEX IF NOT EXISTS idx_utilisateurs_username
    ON utilisateurs(username);

-- Index sur le nom de catégorie (recherche dans la liste)
CREATE INDEX IF NOT EXISTS idx_categories_nom
    ON categories(nom);

-- Index sur la référence produit (recherche fréquente)
CREATE INDEX IF NOT EXISTS idx_produits_reference
    ON produits(reference);

-- Index composite sur nom + référence (pour la recherche combinée)
CREATE INDEX IF NOT EXISTS idx_produits_nom_reference
    ON produits(nom, reference);

-- Index sur la FK categorie_id (accélère les jointures Produit → Categorie)
CREATE INDEX IF NOT EXISTS idx_produits_categorie
    ON produits(categorie_id);

-- Index sur la FK fournisseur_id (accélère les jointures Produit → Fournisseur)
CREATE INDEX IF NOT EXISTS idx_produits_fournisseur
    ON produits(fournisseur_id);

-- Index sur le stock pour les alertes (requête fréquente : stock <= seuil)
CREATE INDEX IF NOT EXISTS idx_produits_stock_alerte
    ON produits(quantite_stock, seuil_alerte);

-- Index sur la FK produit_id dans les mouvements (accélère l'historique par produit)
CREATE INDEX IF NOT EXISTS idx_mouvements_produit
    ON mouvements_stock(produit_id);

-- Index sur la date des mouvements (tri et filtrage par période)
CREATE INDEX IF NOT EXISTS idx_mouvements_date
    ON mouvements_stock(date_mouvement DESC);

-- Index sur le type de mouvement (filtrage ENTREE/SORTIE)
CREATE INDEX IF NOT EXISTS idx_mouvements_type
    ON mouvements_stock(type);


-- =============================================================================
-- SECTION 5 : DONNÉES INITIALES
-- =============================================================================
-- Utilisation de INSERT ... ON CONFLICT DO NOTHING pour permettre
-- la ré-exécution du script sans erreur (idempotent).
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Utilisateur administrateur par défaut
-- -----------------------------------------------------------------------------
-- Le mot de passe "admin123" est stocké sous forme de hash BCrypt.
-- Hash généré avec BCrypt cost factor 10 (standard Spring Security).
-- Pour générer un nouveau hash : utilisez BCryptPasswordEncoder.encode("monMotDePasse")
-- -----------------------------------------------------------------------------

INSERT INTO utilisateurs (username, password, nom_complet, role, actif)
VALUES (
    'admin',
    -- Hash BCrypt de "admin123" (cost = 10)
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'Administrateur GestStock',
    'ROLE_ADMIN',
    TRUE
) ON CONFLICT (username) DO NOTHING;

-- Gestionnaire de stock supplémentaire (mot de passe : gestionnaire123)
INSERT INTO utilisateurs (username, password, nom_complet, role, actif)
VALUES (
    'gestionnaire',
    '$2a$10$YQ8uZCqxFoXVjCzc3J50GeI5BKNozCzBJJUKvuMK4fR/WXDLbT1Hm',
    'Gestionnaire de Stock',
    'ROLE_GESTIONNAIRE',
    TRUE
) ON CONFLICT (username) DO NOTHING;


-- -----------------------------------------------------------------------------
-- Catégories
-- -----------------------------------------------------------------------------
INSERT INTO categories (nom, description) VALUES
    ('Électronique',          'Matériel informatique, électronique grand public'),
    ('Mobilier de bureau',    'Bureaux, chaises, armoires et rangements'),
    ('Fournitures de bureau', 'Papeterie, consommables et accessoires de bureau'),
    ('Hygiène et entretien',  'Produits nettoyants, désinfectants, hygiène'),
    ('Réseau et câblage',     'Câbles, switches, routeurs et accessoires réseau')
ON CONFLICT (nom) DO NOTHING;


-- -----------------------------------------------------------------------------
-- Fournisseurs
-- -----------------------------------------------------------------------------
INSERT INTO fournisseurs (nom, email, telephone, adresse) VALUES
    ('TechPro Distribution', 'contact@techpro.fr',          '+33 1 42 00 11 22', '15 rue de la République, 75001 Paris'),
    ('OfficeWorld SARL',     'commandes@officeworld.fr',    '+33 3 20 55 88 99', '22 avenue Foch, 59000 Lille'),
    ('CleanSupply Pro',      'ventes@cleansupply.fr',       '+33 4 72 33 44 55', '8 quai Perrache, 69002 Lyon')
ON CONFLICT (nom) DO NOTHING;


-- -----------------------------------------------------------------------------
-- Produits
-- -----------------------------------------------------------------------------
-- Utilisation de sous-requêtes pour récupérer les IDs des catégories/fournisseurs
-- et éviter les valeurs en dur (qui pourraient changer selon l'ordre d'insertion).
-- -----------------------------------------------------------------------------
INSERT INTO produits (nom, reference, description, prix_unitaire, quantite_stock, seuil_alerte, unite, categorie_id, fournisseur_id)
SELECT 'Dell Inspiron 15',              'DELL-INS-15',      'Ordinateur portable Dell Inspiron 15 - Intel Core i5',   450000, 12, 3, 'pièce',
       (SELECT id FROM categories WHERE nom = 'Électronique'),
       (SELECT id FROM fournisseurs WHERE nom = 'TechPro Distribution')
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE reference = 'DELL-INS-15');

INSERT INTO produits (nom, reference, description, prix_unitaire, quantite_stock, seuil_alerte, unite, categorie_id, fournisseur_id)
SELECT 'Écran HP 24 pouces',            'HP-MON-24',        'Moniteur Full HD 24 pouces - HP V244',                   125000,  8, 2, 'pièce',
       (SELECT id FROM categories WHERE nom = 'Électronique'),
       (SELECT id FROM fournisseurs WHERE nom = 'TechPro Distribution')
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE reference = 'HP-MON-24');

INSERT INTO produits (nom, reference, description, prix_unitaire, quantite_stock, seuil_alerte, unite, categorie_id, fournisseur_id)
SELECT 'Clavier sans fil Logitech',     'LOG-KB-MK275',     'Combo clavier + souris sans fil Logitech MK275',           18500, 25, 5, 'pièce',
       (SELECT id FROM categories WHERE nom = 'Électronique'),
       (SELECT id FROM fournisseurs WHERE nom = 'TechPro Distribution')
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE reference = 'LOG-KB-MK275');

INSERT INTO produits (nom, reference, description, prix_unitaire, quantite_stock, seuil_alerte, unite, categorie_id, fournisseur_id)
SELECT 'Bureau Standard L-Shaped',      'MOB-BURL-001',     'Bureau en L 160cm x 120cm - Chêne clair',                  85000,  4, 2, 'pièce',
       (SELECT id FROM categories WHERE nom = 'Mobilier de bureau'),
       (SELECT id FROM fournisseurs WHERE nom = 'OfficeWorld SARL')
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE reference = 'MOB-BURL-001');

INSERT INTO produits (nom, reference, description, prix_unitaire, quantite_stock, seuil_alerte, unite, categorie_id, fournisseur_id)
SELECT 'Chaise ergonomique',            'MOB-CHZ-ERG',      'Chaise ergonomique avec appui-tête réglable',               55000,  2, 3, 'pièce',
       (SELECT id FROM categories WHERE nom = 'Mobilier de bureau'),
       (SELECT id FROM fournisseurs WHERE nom = 'OfficeWorld SARL')
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE reference = 'MOB-CHZ-ERG');

INSERT INTO produits (nom, reference, description, prix_unitaire, quantite_stock, seuil_alerte, unite, categorie_id, fournisseur_id)
SELECT 'Ramette papier A4 (500 feuilles)', 'PAP-A4-500',   'Papier blanc A4 80g/m² - 500 feuilles',                      3500,150,20, 'ramette',
       (SELECT id FROM categories WHERE nom = 'Fournitures de bureau'),
       (SELECT id FROM fournisseurs WHERE nom = 'OfficeWorld SARL')
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE reference = 'PAP-A4-500');

INSERT INTO produits (nom, reference, description, prix_unitaire, quantite_stock, seuil_alerte, unite, categorie_id, fournisseur_id)
SELECT 'Câble RJ45 Cat6 (5m)',          'NET-CAB-RJ45-5',   'Câble réseau RJ45 catégorie 6 - 5 mètres',                  2500,  0,10, 'pièce',
       (SELECT id FROM categories WHERE nom = 'Réseau et câblage'),
       (SELECT id FROM fournisseurs WHERE nom = 'TechPro Distribution')
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE reference = 'NET-CAB-RJ45-5');


-- =============================================================================
-- SECTION 6 : REQUÊTES SQL D'ANALYSE (REPORTING)
-- =============================================================================
-- Ces requêtes sont utiles pour le reporting et l'analyse du stock.
-- Elles peuvent être utilisées dans des outils BI ou des exports.
-- =============================================================================

-- ----------------------------------------------------------------------------
-- 6.1 Vue globale du stock par catégorie
-- ----------------------------------------------------------------------------
-- Affiche pour chaque catégorie : le nombre de produits,
-- la valeur totale du stock et le nombre de produits en alerte.
-- ----------------------------------------------------------------------------

/*
SELECT
    COALESCE(c.nom, 'Sans catégorie')                       AS categorie,
    COUNT(p.id)                                             AS nombre_produits,
    SUM(p.quantite_stock)                                   AS stock_total_unites,
    SUM(p.quantite_stock * p.prix_unitaire)                 AS valeur_stock_fcfa,
    SUM(CASE WHEN p.quantite_stock <= p.seuil_alerte
             THEN 1 ELSE 0 END)                             AS produits_en_alerte
FROM produits p
LEFT JOIN categories c ON p.categorie_id = c.id
GROUP BY c.nom
ORDER BY valeur_stock_fcfa DESC;
*/


-- ----------------------------------------------------------------------------
-- 6.2 Produits en rupture ou en alerte de stock
-- ----------------------------------------------------------------------------

/*
SELECT
    p.reference,
    p.nom                                                   AS produit,
    p.quantite_stock                                        AS stock_actuel,
    p.seuil_alerte,
    (p.quantite_stock - p.seuil_alerte)                    AS ecart,
    CASE
        WHEN p.quantite_stock = 0          THEN '🔴 RUPTURE'
        WHEN p.quantite_stock <= p.seuil_alerte THEN '🟠 ALERTE'
        ELSE '🟢 OK'
    END                                                     AS statut,
    COALESCE(f.nom, '—')                                   AS fournisseur
FROM produits p
LEFT JOIN fournisseurs f ON p.fournisseur_id = f.id
WHERE p.quantite_stock <= p.seuil_alerte
ORDER BY p.quantite_stock ASC;
*/


-- ----------------------------------------------------------------------------
-- 6.3 Historique des mouvements avec détails produit
-- ----------------------------------------------------------------------------

/*
SELECT
    m.date_mouvement                                        AS date_heure,
    p.nom                                                   AS produit,
    p.reference,
    m.type                                                  AS mouvement,
    m.quantite,
    m.motif,
    m.utilisateur_createur                                  AS effectue_par
FROM mouvements_stock m
INNER JOIN produits p ON m.produit_id = p.id
ORDER BY m.date_mouvement DESC
LIMIT 50;
*/


-- ----------------------------------------------------------------------------
-- 6.4 Bilan des entrées et sorties par produit (sur les 30 derniers jours)
-- ----------------------------------------------------------------------------

/*
SELECT
    p.nom                                                   AS produit,
    p.reference,
    p.quantite_stock                                        AS stock_actuel,
    COALESCE(SUM(CASE WHEN m.type = 'ENTREE' THEN m.quantite ELSE 0 END), 0) AS total_entrees_30j,
    COALESCE(SUM(CASE WHEN m.type = 'SORTIE' THEN m.quantite ELSE 0 END), 0) AS total_sorties_30j,
    COUNT(m.id)                                             AS nb_mouvements_30j
FROM produits p
LEFT JOIN mouvements_stock m ON p.id = m.produit_id
    AND m.date_mouvement >= NOW() - INTERVAL '30 days'
GROUP BY p.id, p.nom, p.reference, p.quantite_stock
ORDER BY nb_mouvements_30j DESC;
*/


-- ----------------------------------------------------------------------------
-- 6.5 Valeur totale du stock (inventaire financier)
-- ----------------------------------------------------------------------------

/*
SELECT
    COUNT(*)                                                AS nombre_references,
    SUM(quantite_stock)                                     AS unites_en_stock,
    SUM(quantite_stock * prix_unitaire)                     AS valeur_totale_fcfa,
    AVG(prix_unitaire)                                      AS prix_moyen_unitaire,
    MAX(quantite_stock * prix_unitaire)                     AS produit_plus_valuable
FROM produits;
*/


-- ----------------------------------------------------------------------------
-- 6.6 Activité par utilisateur (qui a fait quoi ?)
-- ----------------------------------------------------------------------------

/*
SELECT
    utilisateur_createur                                    AS utilisateur,
    COUNT(*)                                                AS nb_mouvements,
    SUM(CASE WHEN type = 'ENTREE' THEN quantite ELSE 0 END) AS unites_entrees,
    SUM(CASE WHEN type = 'SORTIE' THEN quantite ELSE 0 END) AS unites_sorties,
    MIN(date_mouvement)                                     AS premier_mouvement,
    MAX(date_mouvement)                                     AS dernier_mouvement
FROM mouvements_stock
GROUP BY utilisateur_createur
ORDER BY nb_mouvements DESC;
*/


-- =============================================================================
-- FIN DU SCRIPT
-- =============================================================================
-- RÉSUMÉ DE L'ARCHITECTURE :
--
--   utilisateurs (1) ──── (pas de FK directe vers les autres tables)
--   categories   (1) ──── (N) produits
--   fournisseurs (1) ──── (N) produits
--   produits     (1) ──── (N) mouvements_stock
--
-- CONNEXION DEPUIS SPRING BOOT (application.properties) :
--   spring.datasource.url=jdbc:postgresql://localhost:5432/geststock
--   spring.datasource.username=geststock_user
--   spring.datasource.password=geststock_pass
-- =============================================================================
