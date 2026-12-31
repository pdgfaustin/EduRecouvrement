package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Inscription;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutCreance;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesInscriptionsProjection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InscriptionRepository
        extends JpaRepository<Inscription, UUID> {

    boolean existsByEtablissement_IdEtablissementAndApprenant_IdApprenantAndAnneeAcademique_IdAnneeAcademique(
            UUID idEtablissement,
            UUID idApprenant,
            UUID idAnneeAcademique
    );

    Optional<Inscription>
        findByIdInscriptionAndEtablissement_IdEtablissement(
            UUID idInscription,
            UUID idEtablissement
    );

    List<Inscription>
        findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueOrderByDateInscriptionDesc(
            UUID idEtablissement,
            UUID idAnneeAcademique
    );

    List<Inscription>
        findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueAndPromotion_IdPromotionOrderByDateInscriptionDesc(
            UUID idEtablissement,
            UUID idAnneeAcademique,
            UUID idPromotion
    );

    List<Inscription>
        findAllByEtablissement_IdEtablissementAndApprenant_IdApprenantOrderByDateInscriptionDesc(
            UUID idEtablissement,
            UUID idApprenant
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i FROM Inscription i
        WHERE i.idInscription = :idInscription
        AND i.etablissement.idEtablissement = :idEtablissement
        """)
    Optional<Inscription> rechercherPourModification(
            @Param("idInscription") UUID idInscription,
            @Param("idEtablissement") UUID idEtablissement
    );
    @Query(value = """
        SELECT
            COUNT(*) AS "nombreInscriptions",

            COUNT(*) FILTER (
                WHERE statut_inscription = 'ACTIVE'
            ) AS "nombreInscriptionsActives",

            COUNT(*) FILTER (
                WHERE statut_inscription = 'TERMINEE'
            ) AS "nombreInscriptionsTerminees",

            COUNT(*) FILTER (
                WHERE statut_inscription = 'ANNULEE'
            ) AS "nombreInscriptionsAnnulees"

        FROM inscription

        WHERE id_etablissement = :idEtablissement
          AND id_annee_academique = :idAnneeAcademique
        """, nativeQuery = true)
    StatistiquesInscriptionsProjection statistiquesParAnnee(
            @Param("idEtablissement") UUID idEtablissement,
            @Param("idAnneeAcademique") UUID idAnneeAcademique
    );
}