CREATE TABLE apprenant (
    id_apprenant UUID PRIMARY KEY,
    id_etablissement UUID NOT NULL,
    matricule VARCHAR(50) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    postnom VARCHAR(100),
    prenom VARCHAR(100),
    telephone_contact VARCHAR(30),
    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_apprenant_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement(id_etablissement),

    CONSTRAINT uk_apprenant_matricule
        UNIQUE (id_etablissement, matricule),

    CONSTRAINT uk_apprenant_etablissement_id
        UNIQUE (id_etablissement, id_apprenant)
);