package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Paiement;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutPaiement;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import com.ko2erattitude.edu_recouvrement_api.dto.PaiementRattachementDTO;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaiementRepository
        extends JpaRepository<Paiement, UUID> {

    Optional<Paiement>
        findByIdPaiementAndEtablissement_IdEtablissement(
            UUID idPaiement,
            UUID idEtablissement
    );

    Optional<Paiement>
        findByEtablissement_IdEtablissementAndCleIdempotence(
            UUID idEtablissement,
            String cleIdempotence
    );

    List<Paiement>
        findAllByEtablissement_IdEtablissementAndCreance_IdCreanceOrderByDatePaiementDesc(
            UUID idEtablissement,
            UUID idCreance
    );

    @Query("""
        SELECT COALESCE(SUM(p.montantPaye), 0)
        FROM Paiement p
        WHERE p.etablissement.idEtablissement = :idEtablissement
        AND p.creance.idCreance = :idCreance
        AND p.statutPaiement = :statut
        """)
    BigDecimal totalParCreance(
            @Param("idEtablissement") UUID idEtablissement,
            @Param("idCreance") UUID idCreance,
            @Param("statut") StatutPaiement statut
    );

    @Query("""
        SELECT COALESCE(SUM(p.montantPaye), 0)
        FROM Paiement p
        WHERE p.etablissement.idEtablissement = :idEtablissement
        AND p.transactionExterne.idTransactionExterne = :idTransaction
        AND p.statutPaiement = :statut
        """)
    BigDecimal totalParTransaction(
            @Param("idEtablissement") UUID idEtablissement,
            @Param("idTransaction") UUID idTransaction,
            @Param("statut") StatutPaiement statut
    );
    boolean existsByEtablissement_IdEtablissementAndTransactionExterne_IdTransactionExterneAndCreance_IdCreance(
            UUID idEtablissement,
            UUID idTransactionExterne,
            UUID idCreance
    );

    List<Paiement>
        findAllByEtablissement_IdEtablissementAndTransactionExterne_IdTransactionExterneOrderByDatePaiementDesc(
            UUID idEtablissement,
            UUID idTransactionExterne
    );
    boolean existsByEtablissement_IdEtablissementAndTransactionExterne_IdTransactionExterneAndCreance_IdCreanceAndStatutPaiement(
            UUID idEtablissement,
            UUID idTransactionExterne,
            UUID idCreance,
            StatutPaiement statutPaiement
    );
    @Query("""
        SELECT new com.ko2erattitude.edu_recouvrement_api.dto.PaiementRattachementDTO(
            p.creance.idCreance,
            t.idTransactionExterne
        )
        FROM Paiement p
        LEFT JOIN p.transactionExterne t
        WHERE p.idPaiement = :idPaiement
        AND p.etablissement.idEtablissement = :idEtablissement
        """)
    Optional<PaiementRattachementDTO> rechercherRattachement(
            @Param("idPaiement") UUID idPaiement,
            @Param("idEtablissement") UUID idEtablissement
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p FROM Paiement p
        WHERE p.idPaiement = :idPaiement
        AND p.etablissement.idEtablissement = :idEtablissement
        """)
    Optional<Paiement> rechercherPourModification(
            @Param("idPaiement") UUID idPaiement,
            @Param("idEtablissement") UUID idEtablissement
    );
}