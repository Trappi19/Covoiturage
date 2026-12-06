-- =========================================================
-- Rôle des salariés : ADMIN = gestion des postes (création, modification, suppression)
-- Compte administrateur de démo : admin@entreprise.example (même mot de passe de démo)
-- =========================================================

ALTER TABLE salarie
    ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'SALARIE' AFTER mot_de_passe_hash,
    ADD CONSTRAINT ck_salarie_role CHECK (role IN ('SALARIE', 'ADMIN'));

INSERT INTO salarie (nom, prenom, email, mot_de_passe_hash, role, telephone, poste_id, adresse, latitude, longitude, date_inscription)
VALUES ('Admin', 'Covoiturage', 'admin@entreprise.example',
        '$2a$10$bu8rqdQregUXP.Ypvwxg3u15FvvhZl0.5y6kL8j7XUE60.jcByEJ6', 'ADMIN', NULL,
        (SELECT id FROM poste WHERE libelle = 'Comptabilité — journée'),
        'Place Saint-Sauveur, 14000 Caen', 49.182600, -0.371400, NOW() - INTERVAL 200 DAY);
