INSERT INTO role (nom)
SELECT 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM role WHERE nom = 'ADMIN');

INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, statu)
SELECT 'Admin', 'Système', 'admin@flexos.tn', '$2b$10$Q3mMmfaClbeAUY.B2qGSl.62AD2TUdYdr34sOnVnoTJyH6OFUsUgK', 'actif'
WHERE NOT EXISTS (SELECT 1 FROM utilisateur WHERE email = 'admin@flexos.tn');

INSERT INTO utilisateur_role (utilisateur_id, role_id)
SELECT u.id, r.id FROM utilisateur u, role r
WHERE u.email = 'admin@flexos.tn' AND r.nom = 'ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM utilisateur_role ur WHERE ur.utilisateur_id = u.id AND ur.role_id = r.id
);

INSERT INTO role (nom) SELECT 'COLLABORATEUR' WHERE NOT EXISTS (SELECT 1 FROM role WHERE nom='COLLABORATEUR');

INSERT INTO role (nom) SELECT 'RESPONSABLE_RH' WHERE NOT EXISTS (SELECT 1 FROM role WHERE nom='RESPONSABLE_RH');

INSERT INTO role (nom) SELECT 'RESPONSABLE_PLANNING' WHERE NOT EXISTS (SELECT 1 FROM role WHERE nom='RESPONSABLE_PLANNING');

INSERT INTO solde_conge(utilisateur_id, solde_acquis, solde_pris, solde_restant)
SELECT u.id,30, 0, 30 FROM utilisateur u
WHERE u.email='admin@flexos.tn'
AND NOT EXISTS (SELECT 1 FROM solde_conge WHERE utilisateur_id = u.id);