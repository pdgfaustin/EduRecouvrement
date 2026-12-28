CREATE TABLE etablissement (
    id_etablissement UUID PRIMARY KEY,
    code_etablissement VARCHAR(30) NOT NULL,
    nom_etablissement VARCHAR(150) NOT NULL,
    adresse VARCHAR(255),
    telephone VARCHAR(30),
    email VARCHAR(254),
    devise VARCHAR(3) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_etablissement_code
        UNIQUE (code_etablissement),

    CONSTRAINT ck_etablissement_devise
        CHECK (devise IN ('USD', 'CDF'))
);