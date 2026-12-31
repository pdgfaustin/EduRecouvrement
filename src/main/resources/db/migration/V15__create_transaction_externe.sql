CREATE TABLE transaction_externe (
    id_transaction_externe UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    id_compte_encaissement UUID NOT NULL,

    transaction_id VARCHAR(150) NOT NULL,

    reference_externe VARCHAR(150),

    reference_creance VARCHAR(150),

    reference_apprenant VARCHAR(150),

    montant_transaction NUMERIC(19, 2) NOT NULL,

    frais_transaction NUMERIC(19, 2),

    montant_net_regle NUMERIC(19, 2),

    devise VARCHAR(3) NOT NULL,

    nom_payeur VARCHAR(150),

    telephone_payeur VARCHAR(30),

    statut_transaction VARCHAR(25)
        NOT NULL DEFAULT 'EN_ATTENTE',

    statut_rapprochement VARCHAR(30)
        NOT NULL DEFAULT 'NON_RAPPROCHEE',

    date_transaction TIMESTAMP WITH TIME ZONE NOT NULL,

    date_reception TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    date_confirmation TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_transaction_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT fk_transaction_compte
        FOREIGN KEY (
            id_etablissement,
            id_compte_encaissement,
            devise
        )
        REFERENCES compte_encaissement (
            id_etablissement,
            id_compte_encaissement,
            devise
        ),

    CONSTRAINT uk_transaction_prestataire
        UNIQUE (
            id_etablissement,
            id_compte_encaissement,
            transaction_id
        ),

    CONSTRAINT uk_transaction_etablissement_devise
        UNIQUE (
            id_etablissement,
            id_transaction_externe,
            devise
        ),

    CONSTRAINT chk_transaction_montant
        CHECK (montant_transaction > 0),

    CONSTRAINT chk_transaction_frais
        CHECK (frais_transaction >= 0),

    CONSTRAINT chk_transaction_net
        CHECK (
            montant_net_regle >= 0
            AND montant_net_regle <= montant_transaction
        ),

    CONSTRAINT chk_transaction_coherence_montant
        CHECK (
            montant_transaction =
            montant_net_regle + frais_transaction
        ),

    CONSTRAINT chk_transaction_devise
        CHECK (devise IN ('USD', 'CDF')),

    CONSTRAINT chk_transaction_statut
        CHECK (
            statut_transaction IN (
                'EN_ATTENTE',
                'CONFIRMEE',
                'ECHOUEE',
                'ANNULEE',
                'REMBOURSEE'
            )
        ),

    CONSTRAINT chk_transaction_rapprochement
        CHECK (
            statut_rapprochement IN (
                'NON_RAPPROCHEE',
                'PARTIELLEMENT_RAPPROCHEE',
                'RAPPROCHEE'
            )
        ),

    CONSTRAINT chk_transaction_confirmation
        CHECK (
            statut_transaction <> 'CONFIRMEE'
            OR (
                date_confirmation IS NOT NULL
                AND frais_transaction IS NOT NULL
                AND montant_net_regle IS NOT NULL
            )
        )
);