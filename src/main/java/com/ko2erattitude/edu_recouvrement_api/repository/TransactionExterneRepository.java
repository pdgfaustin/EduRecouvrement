package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.TransactionExterne;

import jakarta.persistence.LockModeType;

import java.time.Instant;

import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesEncaissementProjection;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionExterneRepository
        extends JpaRepository<TransactionExterne, UUID> {

    Optional<TransactionExterne>
        findByEtablissement_IdEtablissementAndCompteEncaissement_IdCompteEncaissementAndTransactionId(
            UUID idEtablissement,
            UUID idCompteEncaissement,
            String transactionId
    );

    Optional<TransactionExterne>
        findByIdTransactionExterneAndEtablissement_IdEtablissement(
            UUID idTransactionExterne,
            UUID idEtablissement
    );

    List<TransactionExterne>
        findAllByEtablissement_IdEtablissementOrderByDateTransactionDesc(
            UUID idEtablissement
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t FROM TransactionExterne t
        WHERE t.idTransactionExterne = :idTransaction
        AND t.etablissement.idEtablissement = :idEtablissement
        """)
    Optional<TransactionExterne> rechercherPourModification(
            @Param("idTransaction") UUID idTransaction,
            @Param("idEtablissement") UUID idEtablissement
    );
    @Query(value = """
        WITH encaissements AS (

            SELECT
                p.date_paiement AS date_operation,
                p.devise,
                CAST('COMPTANT' AS text) AS mode_paiement,

                p.montant_paye AS montant_brut,
                CAST(0 AS numeric) AS montant_commissions,
                p.montant_paye AS montant_net

            FROM paiement p

            WHERE p.id_etablissement = :idEtablissement
              AND p.statut_paiement = 'VALIDE'
              AND p.mode_paiement = 'COMPTANT'
              AND p.id_transaction_externe IS NULL
              AND p.date_paiement >= :debutInclus
              AND p.date_paiement < :finExclue

            UNION ALL

            SELECT
                t.date_transaction AS date_operation,
                t.devise,
                CAST(ce.type_compte AS text) AS mode_paiement,

                t.montant_transaction AS montant_brut,
                COALESCE(t.frais_transaction, 0) AS montant_commissions,
                t.montant_net_regle AS montant_net

            FROM transaction_externe t

            INNER JOIN compte_encaissement ce
                ON ce.id_compte_encaissement = t.id_compte_encaissement
                AND ce.id_etablissement = t.id_etablissement

            WHERE t.id_etablissement = :idEtablissement
              AND t.statut_transaction = 'CONFIRMEE'
              AND t.date_transaction >= :debutInclus
              AND t.date_transaction < :finExclue
        ),

        periodes AS (

            SELECT
                CAST(
                    DATE_TRUNC(
                        CASE CAST(:granularite AS text)
                            WHEN 'JOUR' THEN 'day'
                            WHEN 'MOIS' THEN 'month'
                        END,
                        date_operation AT TIME ZONE 'Africa/Kinshasa'
                    ) AS date
                ) AS periode,

                devise,
                mode_paiement,
                montant_brut,
                montant_commissions,
                montant_net

            FROM encaissements
        )

        SELECT
            periode AS "datePeriode",
            devise AS "devise",
            mode_paiement AS "modePaiement",

            COUNT(*) AS "nombreOperations",

            SUM(montant_brut) AS "montantBrut",

            SUM(montant_commissions) AS "montantCommissions",

            SUM(montant_net) AS "montantNet"

        FROM periodes

        GROUP BY GROUPING SETS (

            (devise),

            (devise, mode_paiement),

            (periode, devise, mode_paiement)

        )

        ORDER BY
            periode NULLS FIRST,
            devise,
            mode_paiement NULLS FIRST

        """, nativeQuery = true)
    List<StatistiquesEncaissementProjection> statistiquesEncaissements(

            @Param("idEtablissement") UUID idEtablissement,

            @Param("debutInclus") Instant debutInclus,

            @Param("finExclue") Instant finExclue,

            @Param("granularite") String granularite
    );
}