CREATE TABLE role (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE utilisateur (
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

CREATE TABLE role_utilisateur(

    utilisateur_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (utilisateur_id, role_id),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
    FOREIGN KEY (role_id) REFERENCES role(id)
);