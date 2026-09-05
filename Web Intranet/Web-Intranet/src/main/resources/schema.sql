CREATE TABLE IF NOT EXISTS role (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS utilisateur (
    id INT AUTO_INCREMENT PRIMARY KEY,

    matricule VARCHAR (50),
    nom VARCHAR(100),
    prenom VARCHAR(100),
    fonction VARCHAR(100),
    email VARCHAR(100) UNIQUE NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    statu VARCHAR(100),
    date_entree DATE,

    responsable_id BIGINT,
    FOREIGN KEY (responsable_id) REFERENCES utilisateur(id)
);


CREATE TABLE IF NOT EXISTS utilisateur_role(
    utilisateur_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (utilisateur_id, role_id),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
    FOREIGN KEY (role_id) REFERENCES role(id)
);

CREATE TABLE IF NOT EXISTS demande_conge(
    id INT AUTO_INCREMENT PRIMARY KEY ,
    utilisateur_id INT , 
    typee VARCHAR(100) NOT NULL,
    date_deb DATE NOT NULL,
    date_fin DATE NOT NULL,
    nbr_jours INT,
    motif VARCHAR(100),
    statu VARCHAR(100) DEFAULT 'En_attente',
    cmnt VARCHAR(100),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
    
);

CREATE TABLE IF NOT EXISTS intervention (
    id INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id INT,
    client VARCHAR(150),
    lieu VARCHAR(150),
    date_interv DATE NOT NULL,
    creneau VARCHAR(50),
    type VARCHAR(50),
    descript VARCHAR(250),
    statu VARCHAR(30) DEFAULT 'planifiee',
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)

);

CREATE TABLE IF NOT EXISTS solde_conge(
    id INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id INT UNIQUE,
    solde_acquis INT DEFAULT 30,
    solde_pris INT DEFAULT 0,
    solde_restant INT DEFAULT 30,
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
);

CREATE TABLE IF NOT EXISTS fiche_intervention (
    id INT AUTO_INCREMENT PRIMARY KEY,
    intervention_id INT UNIQUE,
    date_reelle DATE,
    description_travaux VARCHAR(500),
    materiel VARCHAR(250),
    signature_intervenant VARCHAR(100),
    signature_client VARCHAR(100),
    FOREIGN KEY (intervention_id) REFERENCES intervention(id)
);

CREATE TABLE IF NOT EXISTS autorisation_absence (
    id INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id INT,
    date_abscence DATE NOT NULL,
    heure_debut VARCHAR(10) NOT NULL,
    heure_fin VARCHAR(10) NOT NULL,
    motif VARCHAR(200),
    statu VARCHAR(30) DEFAULT 'en_attent',
    cmnt VARCHAR(200),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
);

ALTER TABLE demande_conge ADD COLUMN IF NOT EXISTS piece_justificative VARCHAR(255);
ALTER TABLE autorisation_absence ADD COLUMN IF NOT EXISTS piece_justificative VARCHAR(255);
ALTER TABLE fiche_intervention ADD COLUMN IF NOT EXISTS statu VARCHAR(30) DEFAULT 'brouillon';