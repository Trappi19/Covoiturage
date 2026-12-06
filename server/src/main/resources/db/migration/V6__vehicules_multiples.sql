-- =========================================================
-- Plusieurs véhicules par salarié (5 au maximum, contrôlé par l'API)
-- et choix du véhicule affiché sur le profil (vehicule_principal_id).
-- =========================================================

-- L'index unique « 1 véhicule par salarié » est remplacé par un index simple (requis par la clé étrangère)
ALTER TABLE vehicule
    ADD INDEX idx_vehicule_salarie (salarie_id),
    DROP INDEX uq_vehicule_salarie;

-- Véhicule affiché sur le profil ; NULL si le salarié n'a aucun véhicule
ALTER TABLE salarie
    ADD COLUMN vehicule_principal_id INT NULL AFTER poste_id,
    ADD CONSTRAINT fk_salarie_vehicule_principal
        FOREIGN KEY (vehicule_principal_id) REFERENCES vehicule (id) ON DELETE SET NULL;

-- Jeu de données : chaque salarié affiche le véhicule qu'il possède déjà
UPDATE salarie s
JOIN vehicule v ON v.salarie_id = s.id
SET s.vehicule_principal_id = v.id;
