CREATE TABLE utilisateur (
    id_utilisateur UUID PRIMARY KEY,
    id_etablissement UUID,
    id_apprenant UUID,
    nom_complet VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_utilisateur_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement(id_etablissement),

    CONSTRAINT fk_utilisateur_apprenant
        FOREIGN KEY (id_etablissement, id_apprenant)
        REFERENCES apprenant(id_etablissement, id_apprenant),

    CONSTRAINT uk_utilisateur_email
        UNIQUE (email),

    CONSTRAINT uk_utilisateur_apprenant
        UNIQUE (id_apprenant),

    CONSTRAINT uk_utilisateur_etablissement_id
        UNIQUE (id_etablissement, id_utilisateur),

    CONSTRAINT ck_utilisateur_email_normalise
        CHECK (email = LOWER(TRIM(email)) AND email <> ''),

    CONSTRAINT ck_utilisateur_role
        CHECK (role IN (
            'ADMIN_PLATEFORME',
            'ADMIN_ETABLISSEMENT',
            'AGENT_FINANCIER',
            'APPRENANT',
            'PARENT_TUTEUR'
        )),

    CONSTRAINT ck_utilisateur_rattachement
        CHECK (
            (
                role = 'ADMIN_PLATEFORME'
                AND id_etablissement IS NULL
                AND id_apprenant IS NULL
            )
            OR
            (
                role = 'APPRENANT'
                AND id_etablissement IS NOT NULL
                AND id_apprenant IS NOT NULL
            )
            OR
            (
                role IN (
                    'ADMIN_ETABLISSEMENT',
                    'AGENT_FINANCIER',
                    'PARENT_TUTEUR'
                )
                AND id_etablissement IS NOT NULL
                AND id_apprenant IS NULL
            )
        )
);