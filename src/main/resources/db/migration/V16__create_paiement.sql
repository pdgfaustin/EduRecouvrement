ALTER TABLE creance
ADD CONSTRAINT uk_creance_etablissement_id_devise
UNIQUE (
    id_etablissement,
    id_creance,
    devise
);

CREATE TABLE paiement (
    id_paiement UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    id_creance UUID NOT NULL,

    id_utilisateur UUID,

    id_transaction_externe UUID,

    reference_paiement VARCHAR(100) NOT NULL,

    cle_idempotence VARCHAR(150) NOT NULL,

    montant_paye NUMERIC(19, 2) NOT NULL,

    devise VARCHAR(3) NOT NULL,

    mode_paiement VARCHAR(20) NOT NULL,

    origine_paiement VARCHAR(20) NOT NULL,

    statut_paiement VARCHAR(20)
        NOT NULL DEFAULT 'VALIDE',

    date_paiement TIMESTAMP WITH TIME ZONE NOT NULL,

    date_enregistrement TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    date_annulation TIMESTAMP WITH TIME ZONE,

    motif_annulation VARCHAR(500),

    id_utilisateur_annulation UUID,

    CONSTRAINT fk_paiement_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT fk_paiement_creance
        FOREIGN KEY (
            id_etablissement,
            id_creance,
            devise
        )
        REFERENCES creance (
            id_etablissement,
            id_creance,
            devise
        ),

    CONSTRAINT fk_paiement_utilisateur
        FOREIGN KEY (id_etablissement, id_utilisateur)
        REFERENCES utilisateur (
            id_etablissement, id_utilisateur
        ),

    CONSTRAINT fk_paiement_transaction
        FOREIGN KEY (
            id_etablissement,
            id_transaction_externe,
            devise
        )
        REFERENCES transaction_externe (
            id_etablissement,
            id_transaction_externe,
            devise
        ),

    CONSTRAINT fk_paiement_utilisateur_annulation
        FOREIGN KEY (
            id_etablissement,
            id_utilisateur_annulation
        )
        REFERENCES utilisateur (
            id_etablissement,
            id_utilisateur
        ),

    CONSTRAINT uk_paiement_reference
        UNIQUE (
            id_etablissement,
            reference_paiement
        ),

    CONSTRAINT uk_paiement_idempotence
        UNIQUE (
            id_etablissement,
            cle_idempotence
        ),

    CONSTRAINT uk_paiement_transaction_creance
        UNIQUE (
            id_etablissement,
            id_transaction_externe,
            id_creance
        ),

    CONSTRAINT chk_paiement_montant
        CHECK (montant_paye > 0),

    CONSTRAINT chk_paiement_devise
        CHECK (devise IN ('USD', 'CDF')),

    CONSTRAINT chk_paiement_mode
        CHECK (
            mode_paiement IN (
                'COMPTANT',
                'BANQUE',
                'MOBILE_MONEY'
            )
        ),

    CONSTRAINT chk_paiement_origine
        CHECK (
            origine_paiement IN (
                'MANUELLE',
                'WEBHOOK',
                'IMPORTATION'
            )
        ),

    CONSTRAINT chk_paiement_statut
        CHECK (
            statut_paiement IN ('VALIDE', 'ANNULE')
        ),

    CONSTRAINT chk_paiement_transaction_mode
        CHECK (
            (
                mode_paiement = 'COMPTANT'
                AND id_transaction_externe IS NULL
            )
            OR (
                mode_paiement IN ('BANQUE', 'MOBILE_MONEY')
                AND id_transaction_externe IS NOT NULL
            )
        ),

    CONSTRAINT chk_paiement_agent
        CHECK (
            origine_paiement <> 'MANUELLE'
            OR id_utilisateur IS NOT NULL
        ),

    CONSTRAINT chk_paiement_webhook
        CHECK (
            origine_paiement <> 'WEBHOOK'
            OR id_transaction_externe IS NOT NULL
        ),

    CONSTRAINT chk_paiement_annulation
        CHECK (
            (
                statut_paiement = 'VALIDE'
                AND date_annulation IS NULL
                AND motif_annulation IS NULL
                AND id_utilisateur_annulation IS NULL
            )
            OR (
                statut_paiement = 'ANNULE'
                AND date_annulation IS NOT NULL
                AND motif_annulation IS NOT NULL
                AND id_utilisateur_annulation IS NOT NULL
            )
        )
);

CREATE INDEX idx_paiement_creance_statut
    ON paiement (
        id_etablissement,
        id_creance,
        statut_paiement
    );