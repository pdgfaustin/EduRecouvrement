ALTER TABLE paiement
DROP CONSTRAINT uk_paiement_transaction_creance;

CREATE UNIQUE INDEX uk_paiement_transaction_creance_active
ON paiement (
    id_etablissement,
    id_transaction_externe,
    id_creance
)
WHERE id_transaction_externe IS NOT NULL
AND statut_paiement = 'VALIDE';