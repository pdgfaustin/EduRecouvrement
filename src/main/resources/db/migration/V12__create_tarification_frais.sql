CREATE TABLE tarification_frais (
    id_tarification_frais UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    id_frais UUID NOT NULL,

    id_annee_academique UUID NOT NULL,

    id_niveau UUID NOT NULL,

    montant_prevu NUMERIC(19, 2) NOT NULL,

    devise VARCHAR(3) NOT NULL,

    periodicite VARCHAR(20) NOT NULL DEFAULT 'ANNUELLE',

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_tarification_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT fk_tarification_frais
        FOREIGN KEY (id_etablissement, id_frais)
        REFERENCES frais (id_etablissement, id_frais),

    CONSTRAINT fk_tarification_annee
        FOREIGN KEY (id_etablissement, id_annee_academique)
        REFERENCES annee_academique (
            id_etablissement,
            id_annee_academique
        ),

    CONSTRAINT fk_tarification_niveau
        FOREIGN KEY (id_etablissement, id_niveau)
        REFERENCES niveau (id_etablissement, id_niveau),

    CONSTRAINT uk_tarification_frais_annee_niveau
        UNIQUE (
            id_etablissement,
            id_frais,
            id_annee_academique,
            id_niveau
        ),

    CONSTRAINT uk_tarification_etablissement_id
        UNIQUE (id_etablissement, id_tarification_frais),

    CONSTRAINT chk_tarification_montant
        CHECK (montant_prevu > 0),

    CONSTRAINT chk_tarification_devise
        CHECK (devise IN ('USD', 'CDF')),

    CONSTRAINT chk_tarification_periodicite
        CHECK (
            periodicite IN (
                'ANNUELLE',
                'SEMESTRIELLE',
                'TRIMESTRIELLE',
                'MENSUELLE'
            )
        )
);

CREATE INDEX idx_tarification_annee_niveau
    ON tarification_frais (
        id_etablissement,
        id_annee_academique,
        id_niveau
    );