INSERT INTO role (nom) VALUES ('ADMIN');

INSERT INTO utilisateur(nom, prenom , email , mot_de_passe, statu) 
VALUES ('Admin', 'Système', 'admin@flexos.tn', '$2b$10$Q3mMmfaClbeAUY.B2qGSl.62AD2TUdYdr34sOnVnoTJyH6OFUsUgK', 'actif');
INSERT INTO role_utilisateur (utilisateur_id, role_id) VALUES (1, 1);