ALTER TABLE transaction_externe

    ADD COLUMN politique_commission VARCHAR(20),

    ADD COLUMN montant_imputable NUMERIC(19, 2),

    ADD COLUMN id_utilisateur_politique_commission UUID,

    ADD COLUMN date_definition_politique
        TIMESTAMP WITH TIME ZONE;

ALTER TABLE transaction_externe

    ADD CONSTRAINT fk_transaction_utilisateur_politique
        FOREIGN KEY (
            id_etablissement,
            id_utilisateur_politique_commission
        )
        REFERENCES utilisateur (
            id_etablissement,
            id_utilisateur
        ),

    ADD CONSTRAINT chk_transaction_politique_commission
        CHECK (
            (
                politique_commission IS NULL
                AND montant_imputable IS NULL
                AND id_utilisateur_politique_commission IS NULL
                AND date_definition_politique IS NULL
            )
            OR (
                politique_commission IS NOT NULL
                AND montant_imputable IS NOT NULL
                AND montant_net_regle IS NOT NULL
                AND id_utilisateur_politique_commission IS NOT NULL
                AND date_definition_politique IS NOT NULL
                AND (
                    (
                        politique_commission = 'ETABLISSEMENT'
                        AND montant_imputable = montant_transaction
                    )
                    OR (
                        politique_commission = 'PAYEUR'
                        AND montant_imputable = montant_net_regle
                    )
                )
            )
        );