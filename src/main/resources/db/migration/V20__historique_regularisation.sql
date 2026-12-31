ALTER TABLE creance

    ADD COLUMN annulee_par_inscription
        BOOLEAN NOT NULL DEFAULT FALSE,

    ADD CONSTRAINT chk_creance_annulation_inscription
        CHECK (
            annulee_par_inscription = FALSE
            OR statut_creance = 'ANNULEE'
        ),

    ADD CONSTRAINT uk_creance_inscription_id
        UNIQUE (
            id_etablissement,
            id_inscription,
            id_creance
        );

CREATE TABLE historique_regularisation (

    id_historique_regularisation UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    id_inscription UUID NOT NULL,

    id_creance UUID,

    id_utilisateur UUID NOT NULL,

    type_evenement VARCHAR(30) NOT NULL,

    ancien_statut VARCHAR(20) NOT NULL,

    nouveau_statut VARCHAR(20) NOT NULL,

    motif VARCHAR(500) NOT NULL,

    date_evenement TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_regularisation_inscription
        FOREIGN KEY (id_etablissement, id_inscription)
        REFERENCES inscription (
            id_etablissement,
            id_inscription
        ),

    CONSTRAINT fk_regularisation_creance
        FOREIGN KEY (
            id_etablissement,
            id_inscription,
            id_creance
        )
        REFERENCES creance (
            id_etablissement,
            id_inscription,
            id_creance
        ),

    CONSTRAINT fk_regularisation_utilisateur
        FOREIGN KEY (
            id_etablissement,
            id_utilisateur
        )
        REFERENCES utilisateur (
            id_etablissement,
            id_utilisateur
        ),

    CONSTRAINT chk_regularisation_motif
        CHECK (btrim(motif) <> ''),

    CONSTRAINT chk_regularisation_transition
        CHECK (
            (
                type_evenement = 'ANNULATION_INSCRIPTION'
                AND ancien_statut = 'ACTIVE'
                AND nouveau_statut = 'ANNULEE'
            )
            OR (
                type_evenement = 'REACTIVATION_INSCRIPTION'
                AND ancien_statut = 'ANNULEE'
                AND nouveau_statut = 'ACTIVE'
            )
            OR (
                type_evenement = 'FINALISATION_INSCRIPTION'
                AND id_creance IS NULL
                AND ancien_statut = 'ACTIVE'
                AND nouveau_statut = 'TERMINEE'
            )
        )
);

CREATE INDEX idx_regularisation_inscription
    ON historique_regularisation (
        id_etablissement,
        id_inscription,
        date_evenement
    );