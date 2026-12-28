ALTER TABLE utilisateur
    ADD CONSTRAINT uk_utilisateur_etablissement_id_role
    UNIQUE (id_etablissement, id_utilisateur, role);

CREATE TABLE responsable_apprenant (
    id_responsable_apprenant UUID PRIMARY KEY,
    id_etablissement UUID NOT NULL,
    id_utilisateur UUID NOT NULL,
    id_apprenant UUID NOT NULL,

    role_responsable VARCHAR(30)
        NOT NULL DEFAULT 'PARENT_TUTEUR',

    lien_parente VARCHAR(30) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,

    date_creation TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_responsable_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement(id_etablissement),

    CONSTRAINT fk_responsable_utilisateur
        FOREIGN KEY (
            id_etablissement,
            id_utilisateur,
            role_responsable
        )
        REFERENCES utilisateur(
            id_etablissement,
            id_utilisateur,
            role
        ),

    CONSTRAINT fk_responsable_apprenant
        FOREIGN KEY (id_etablissement, id_apprenant)
        REFERENCES apprenant(id_etablissement, id_apprenant),

    CONSTRAINT uk_responsable_apprenant
        UNIQUE (id_etablissement, id_utilisateur, id_apprenant),

    CONSTRAINT ck_responsable_role
        CHECK (role_responsable = 'PARENT_TUTEUR'),

    CONSTRAINT ck_responsable_lien_parente
        CHECK (lien_parente IN (
            'PERE',
            'MERE',
            'TUTEUR_LEGAL',
            'AUTRE_RESPONSABLE'
        ))
);