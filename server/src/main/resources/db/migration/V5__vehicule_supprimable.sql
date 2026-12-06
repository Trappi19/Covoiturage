-- =========================================================
-- Un salarié peut supprimer son véhicule même s'il a déjà fait des trajets :
-- les trajets passés sont conservés (historique, points du classement) sans véhicule associé.
-- La suppression reste refusée par l'API tant que des trajets planifiés à venir utilisent le véhicule.
-- =========================================================

ALTER TABLE trajet DROP FOREIGN KEY fk_trajet_vehicule;
ALTER TABLE trajet MODIFY vehicule_id INT NULL;
ALTER TABLE trajet
    ADD CONSTRAINT fk_trajet_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicule (id) ON DELETE SET NULL;
