CREATE TABLE promotion (
    id_promotion UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    id_niveau UUID NOT NULL,

    code_promotion VARCHAR(50) NOT NULL,

    libelle_promotion VARCHAR(150) NOT NULL,

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_promotion_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT fk_promotion_niveau
        FOREIGN KEY (id_etablissement, id_niveau)
        REFERENCES niveau (id_etablissement, id_niveau),

    CONSTRAINT uk_promotion_etablissement_code
        UNIQUE (id_etablissement, code_promotion),

    CONSTRAINT uk_promotion_etablissement_id
        UNIQUE (id_etablissement, id_promotion),

    CONSTRAINT chk_promotion_code
        CHECK (
            code_promotion ~ '^[A-Z0-9][A-Z0-9_-]{0,49}$'
        )
);