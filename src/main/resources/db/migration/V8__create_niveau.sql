CREATE TABLE niveau (
    id_niveau UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    code_niveau VARCHAR(30) NOT NULL,

    libelle_niveau VARCHAR(120) NOT NULL,

    ordre_niveau INTEGER NOT NULL,

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_niveau_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT uk_niveau_etablissement_code
        UNIQUE (id_etablissement, code_niveau),

    CONSTRAINT uk_niveau_etablissement_id
        UNIQUE (id_etablissement, id_niveau),

    CONSTRAINT chk_niveau_ordre
        CHECK (ordre_niveau > 0),

    CONSTRAINT chk_niveau_code
        CHECK (code_niveau ~ '^[A-Z0-9][A-Z0-9_-]{0,29}$')
);