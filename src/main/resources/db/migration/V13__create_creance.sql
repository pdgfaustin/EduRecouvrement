CREATE TABLE creance (
    id_creance UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    id_inscription UUID NOT NULL,

    id_tarification_frais UUID NOT NULL,

    periode VARCHAR(30) NOT NULL,

    montant_prevu NUMERIC(19, 2) NOT NULL,

    montant_initial_paye NUMERIC(19, 2) NOT NULL DEFAULT 0,

    devise VARCHAR(3) NOT NULL,

    date_echeance DATE NOT NULL,

    date_creation TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    statut_creance VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT fk_creance_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT fk_creance_inscription
        FOREIGN KEY (id_etablissement, id_inscription)
        REFERENCES inscription (
            id_etablissement,
            id_inscription
        ),

    CONSTRAINT fk_creance_tarification
        FOREIGN KEY (id_etablissement, id_tarification_frais)
        REFERENCES tarification_frais (
            id_etablissement,
            id_tarification_frais
        ),

    CONSTRAINT uk_creance_inscription_tarification_periode
        UNIQUE (
            id_etablissement,
            id_inscription,
            id_tarification_frais,
            periode
        ),

    CONSTRAINT uk_creance_etablissement_id
        UNIQUE (id_etablissement, id_creance),

    CONSTRAINT chk_creance_montant
        CHECK (montant_prevu > 0),

    CONSTRAINT chk_creance_montant_initial
        CHECK (
            montant_initial_paye >= 0
            AND montant_initial_paye <= montant_prevu
        ),

    CONSTRAINT chk_creance_devise
        CHECK (devise IN ('USD', 'CDF')),

    CONSTRAINT chk_creance_statut
        CHECK (
            statut_creance IN ('ACTIVE', 'ANNULEE')
        )
);

CREATE INDEX idx_creance_echeance
    ON creance (
        id_etablissement,
        statut_creance,
        date_echeance
    );