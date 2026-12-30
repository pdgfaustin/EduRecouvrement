CREATE TABLE frais (
    id_frais UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    code_frais VARCHAR(50) NOT NULL,

    libelle_frais VARCHAR(150) NOT NULL,

    description VARCHAR(500),

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_frais_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT uk_frais_etablissement_code
        UNIQUE (id_etablissement, code_frais),

    CONSTRAINT uk_frais_etablissement_id
        UNIQUE (id_etablissement, id_frais),

    CONSTRAINT chk_frais_code
        CHECK (code_frais ~ '^[A-Z0-9][A-Z0-9_-]{0,49}$')
);