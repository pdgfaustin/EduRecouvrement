CREATE TABLE inscription (
    id_inscription UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    id_apprenant UUID NOT NULL,

    id_annee_academique UUID NOT NULL,

    id_promotion UUID NOT NULL,

    date_inscription DATE NOT NULL DEFAULT CURRENT_DATE,

    statut_inscription VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT fk_inscription_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT fk_inscription_apprenant
        FOREIGN KEY (id_etablissement, id_apprenant)
        REFERENCES apprenant (id_etablissement, id_apprenant),

    CONSTRAINT fk_inscription_annee
        FOREIGN KEY (id_etablissement, id_annee_academique)
        REFERENCES annee_academique (
            id_etablissement, id_annee_academique
        ),

    CONSTRAINT fk_inscription_promotion
        FOREIGN KEY (id_etablissement, id_promotion)
        REFERENCES promotion (id_etablissement, id_promotion),

    CONSTRAINT uk_inscription_apprenant_annee
        UNIQUE (
            id_etablissement,
            id_apprenant,
            id_annee_academique
        ),

    CONSTRAINT uk_inscription_etablissement_id
        UNIQUE (id_etablissement, id_inscription),

    CONSTRAINT chk_inscription_statut
        CHECK (
            statut_inscription IN (
                'ACTIVE', 'ANNULEE', 'TERMINEE'
            )
        )
);

CREATE INDEX idx_inscription_annee_promotion
    ON inscription (
        id_etablissement,
        id_annee_academique,
        id_promotion
    );