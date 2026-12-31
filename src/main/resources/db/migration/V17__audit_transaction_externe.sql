ALTER TABLE transaction_externe
    ADD COLUMN origine_reception VARCHAR(20)
        NOT NULL DEFAULT 'MANUELLE',

    ADD COLUMN origine_confirmation VARCHAR(20),

    ADD COLUMN id_utilisateur_reception UUID,

    ADD COLUMN id_utilisateur_confirmation UUID,

    ADD COLUMN reference_confirmation VARCHAR(200);

ALTER TABLE transaction_externe
    ADD CONSTRAINT fk_transaction_utilisateur_reception
        FOREIGN KEY (
            id_etablissement,
            id_utilisateur_reception
        )
        REFERENCES utilisateur (
            id_etablissement,
            id_utilisateur
        ),

    ADD CONSTRAINT fk_transaction_utilisateur_confirmation
        FOREIGN KEY (
            id_etablissement,
            id_utilisateur_confirmation
        )
        REFERENCES utilisateur (
            id_etablissement,
            id_utilisateur
        ),

    ADD CONSTRAINT chk_transaction_origine_reception
        CHECK (
            origine_reception IN (
                'MANUELLE',
                'WEBHOOK',
                'IMPORTATION'
            )
        ),

    ADD CONSTRAINT chk_transaction_origine_confirmation
        CHECK (
            origine_confirmation IN (
                'MANUELLE',
                'WEBHOOK',
                'IMPORTATION'
            )
        ),

    ADD CONSTRAINT chk_transaction_reception_manuelle
        CHECK (
            origine_reception <> 'MANUELLE'
            OR id_utilisateur_reception IS NOT NULL
        ),

    ADD CONSTRAINT chk_transaction_confirmation_manuelle
        CHECK (
            origine_confirmation <> 'MANUELLE'
            OR (
                id_utilisateur_confirmation IS NOT NULL
                AND reference_confirmation IS NOT NULL
                AND btrim(reference_confirmation) <> ''
            )
        ),

    ADD CONSTRAINT chk_transaction_origine_confirmee
        CHECK (
            statut_transaction <> 'CONFIRMEE'
            OR origine_confirmation IS NOT NULL
        );