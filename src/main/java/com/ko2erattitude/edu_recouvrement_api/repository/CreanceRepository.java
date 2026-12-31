package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Creance;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutCreance;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ko2erattitude.edu_recouvrement_api.repository.projection.CreanceEnRetardProjection;

import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesRecouvrementGroupeProjection;

import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesCreancesProjection;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreanceRepository
        extends JpaRepository<Creance, UUID> {

    boolean existsByEtablissement_IdEtablissementAndInscription_IdInscriptionAndTarificationFrais_IdTarificationFraisAndPeriode(
            UUID idEtablissement,
            UUID idInscription,
            UUID idTarificationFrais,
            String periode
    );

    Optional<Creance>
        findByIdCreanceAndEtablissement_IdEtablissement(
            UUID idCreance,
            UUID idEtablissement
    );

    List<Creance>
        findAllByEtablissement_IdEtablissementAndInscription_IdInscriptionOrderByDateEcheanceAsc(
            UUID idEtablissement,
            UUID idInscription
    );

    List<Creance>
        findAllByEtablissement_IdEtablissementAndInscription_AnneeAcademique_IdAnneeAcademiqueOrderByDateEcheanceAsc(
            UUID idEtablissement,
            UUID idAnneeAcademique
    );

    boolean existsByEtablissement_IdEtablissementAndTarificationFrais_IdTarificationFrais(
            UUID idEtablissement,
            UUID idTarificationFrais
    );
    boolean existsByEtablissement_IdEtablissementAndInscription_IdInscriptionAndStatutCreance(
            UUID idEtablissement,
            UUID idInscription,
            StatutCreance statutCreance
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Creance c
        WHERE c.idCreance = :idCreance
        AND c.etablissement.idEtablissement = :idEtablissement
        """)
    Optional<Creance> rechercherPourModification(
            @Param("idCreance") UUID idCreance,
            @Param("idEtablissement") UUID idEtablissement
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Creance c
        WHERE c.inscription.idInscription = :idInscription
        AND c.etablissement.idEtablissement = :idEtablissement
        ORDER BY c.idCreance
        """)
    List<Creance> verrouillerParInscription(
            @Param("idInscription") UUID idInscription,
            @Param("idEtablissement") UUID idEtablissement
    );
    List<Creance> findAllByEtablissement_IdEtablissementAndInscription_Apprenant_IdApprenantOrderByDateEcheanceAsc(
            UUID idEtablissement,
            UUID idApprenant
    );
    @Query(value = """
        WITH creances_annee AS (

            SELECT
                c.id_creance,
                c.devise,
                c.montant_prevu,
                c.montant_initial_paye,
                c.date_echeance,
                c.statut_creance

            FROM creance c

            INNER JOIN inscription i
                ON i.id_inscription = c.id_inscription
                AND i.id_etablissement = c.id_etablissement

            WHERE c.id_etablissement = :idEtablissement
              AND i.id_annee_academique = :idAnneeAcademique
        ),

        paiements_valides AS (

            SELECT
                p.id_creance,
                SUM(p.montant_paye) AS total_paye

            FROM paiement p

            INNER JOIN creances_annee c
                ON c.id_creance = p.id_creance

            WHERE p.id_etablissement = :idEtablissement
              AND p.statut_paiement = 'VALIDE'
              AND c.statut_creance = 'ACTIVE'

            GROUP BY p.id_creance
        ),

        soldes AS (

            SELECT
                c.*,

                COALESCE(c.montant_initial_paye, 0)
                    + COALESCE(p.total_paye, 0) AS montant_paye,

                c.montant_prevu
                    - COALESCE(c.montant_initial_paye, 0)
                    - COALESCE(p.total_paye, 0) AS reste

            FROM creances_annee c

            LEFT JOIN paiements_valides p
                ON p.id_creance = c.id_creance
        )

        SELECT
            devise AS "devise",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ) AS "nombreCreancesActives",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ANNULEE'
            ) AS "nombreCreancesAnnulees",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ACTIVE'
                  AND reste = 0
            ) AS "nombreCreancesSoldees",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ACTIVE'
                  AND reste > 0
                  AND date_echeance < :dateReference
            ) AS "nombreCreancesEnRetard",

            COALESCE(SUM(montant_prevu) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ), 0) AS "montantPrevu",

            COALESCE(SUM(montant_paye) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ), 0) AS "montantPaye",

            COALESCE(SUM(reste) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ), 0) AS "resteAPayer",

            COALESCE(SUM(reste) FILTER (
                WHERE statut_creance = 'ACTIVE'
                  AND reste > 0
                  AND date_echeance < :dateReference
            ), 0) AS "montantEnRetard"

        FROM soldes

        GROUP BY devise

        ORDER BY devise
        """, nativeQuery = true)
    List<StatistiquesCreancesProjection> statistiquesRecouvrementParAnnee(
            @Param("idEtablissement") UUID idEtablissement,
            @Param("idAnneeAcademique") UUID idAnneeAcademique,
            @Param("dateReference") LocalDate dateReference
    );
    @Query(value = """
        WITH creances_annee AS (

            SELECT
                c.id_creance,
                c.devise,
                c.montant_prevu,
                c.montant_initial_paye,
                c.date_echeance,
                c.statut_creance,

                CASE CAST(:axe AS text)
                    WHEN 'NIVEAU' THEN n.id_niveau
                    WHEN 'PROMOTION' THEN pr.id_promotion
                    WHEN 'FRAIS' THEN f.id_frais
                END AS id_groupe,

                CASE CAST(:axe AS text)
                    WHEN 'NIVEAU' THEN n.code_niveau
                    WHEN 'PROMOTION' THEN pr.code_promotion
                    WHEN 'FRAIS' THEN f.code_frais
                END AS code_groupe,

                CASE CAST(:axe AS text)
                    WHEN 'NIVEAU' THEN n.libelle_niveau
                    WHEN 'PROMOTION' THEN pr.libelle_promotion
                    WHEN 'FRAIS' THEN f.libelle_frais
                END AS libelle_groupe

            FROM creance c

            INNER JOIN inscription i
                ON i.id_inscription = c.id_inscription
                AND i.id_etablissement = c.id_etablissement

            INNER JOIN promotion pr
                ON pr.id_promotion = i.id_promotion
                AND pr.id_etablissement = i.id_etablissement

            INNER JOIN tarification_frais tf
                ON tf.id_tarification_frais = c.id_tarification_frais
                AND tf.id_etablissement = c.id_etablissement

            INNER JOIN niveau n
                ON n.id_niveau = tf.id_niveau
                AND n.id_etablissement = c.id_etablissement

            INNER JOIN frais f
                ON f.id_frais = tf.id_frais
                AND f.id_etablissement = c.id_etablissement

            WHERE c.id_etablissement = :idEtablissement
              AND i.id_annee_academique = :idAnneeAcademique
        ),

        paiements_valides AS (

            SELECT
                p.id_creance,
                SUM(p.montant_paye) AS total_paye

            FROM paiement p

            INNER JOIN creances_annee c
                ON c.id_creance = p.id_creance

            WHERE p.id_etablissement = :idEtablissement
              AND p.statut_paiement = 'VALIDE'
              AND c.statut_creance = 'ACTIVE'

            GROUP BY p.id_creance
        ),

        soldes AS (

            SELECT
                c.*,

                COALESCE(c.montant_initial_paye, 0)
                    + COALESCE(p.total_paye, 0) AS montant_paye,

                c.montant_prevu
                    - COALESCE(c.montant_initial_paye, 0)
                    - COALESCE(p.total_paye, 0) AS reste

            FROM creances_annee c

            LEFT JOIN paiements_valides p
                ON p.id_creance = c.id_creance
        )

        SELECT
            id_groupe AS "idGroupe",
            code_groupe AS "codeGroupe",
            libelle_groupe AS "libelleGroupe",

            devise AS "devise",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ) AS "nombreCreancesActives",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ANNULEE'
            ) AS "nombreCreancesAnnulees",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ACTIVE'
                  AND reste = 0
            ) AS "nombreCreancesSoldees",

            COUNT(*) FILTER (
                WHERE statut_creance = 'ACTIVE'
                  AND reste > 0
                  AND date_echeance < :dateReference
            ) AS "nombreCreancesEnRetard",

            COALESCE(SUM(montant_prevu) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ), 0) AS "montantPrevu",

            COALESCE(SUM(montant_paye) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ), 0) AS "montantPaye",

            COALESCE(SUM(reste) FILTER (
                WHERE statut_creance = 'ACTIVE'
            ), 0) AS "resteAPayer",

            COALESCE(SUM(reste) FILTER (
                WHERE statut_creance = 'ACTIVE'
                  AND reste > 0
                  AND date_echeance < :dateReference
            ), 0) AS "montantEnRetard"

        FROM soldes

        GROUP BY
            id_groupe,
            code_groupe,
            libelle_groupe,
            devise

        ORDER BY libelle_groupe, id_groupe, devise
        """, nativeQuery = true)
    List<StatistiquesRecouvrementGroupeProjection> statistiquesParAxe(
            @Param("idEtablissement") UUID idEtablissement,
            @Param("idAnneeAcademique") UUID idAnneeAcademique,
            @Param("axe") String axe,
            @Param("dateReference") LocalDate dateReference
    );
    String SQL_CREANCES_EN_RETARD = """
        WITH candidates AS (

            SELECT
                c.id_creance,
                c.id_inscription,
                a.id_apprenant,
                a.matricule,
                a.nom,
                a.postnom,
                a.prenom,

                pr.id_promotion,
                pr.libelle_promotion,

                f.id_frais,
                f.libelle_frais,

                c.periode,
                c.devise,
                c.montant_prevu,
                c.montant_initial_paye,
                c.date_echeance,

                CAST(:dateReference AS date)
                    - c.date_echeance AS jours_retard

            FROM creance c

            INNER JOIN inscription i
                ON i.id_inscription = c.id_inscription
                AND i.id_etablissement = c.id_etablissement

            INNER JOIN apprenant a
                ON a.id_apprenant = i.id_apprenant
                AND a.id_etablissement = i.id_etablissement

            INNER JOIN promotion pr
                ON pr.id_promotion = i.id_promotion
                AND pr.id_etablissement = i.id_etablissement

            INNER JOIN tarification_frais tf
                ON tf.id_tarification_frais = c.id_tarification_frais
                AND tf.id_etablissement = c.id_etablissement

            INNER JOIN frais f
                ON f.id_frais = tf.id_frais
                AND f.id_etablissement = c.id_etablissement

            WHERE c.id_etablissement = :idEtablissement

              AND i.id_annee_academique = :idAnneeAcademique

              AND c.statut_creance = 'ACTIVE'

              AND c.date_echeance < :dateReference

              AND CAST(:dateReference AS date) - c.date_echeance
                    >= :joursRetardMinimum

              AND (
                    CAST(:idPromotion AS uuid) IS NULL
                    OR i.id_promotion = CAST(:idPromotion AS uuid)
              )

              AND (
                    CAST(:idNiveau AS uuid) IS NULL
                    OR tf.id_niveau = CAST(:idNiveau AS uuid)
              )

              AND (
                    CAST(:idFrais AS uuid) IS NULL
                    OR tf.id_frais = CAST(:idFrais AS uuid)
              )

              AND (
                    CAST(:devise AS text) IS NULL
                    OR c.devise = CAST(:devise AS text)
              )

              AND strpos(
                    LOWER(CONCAT_WS(' ',
                        a.matricule, a.nom, a.postnom, a.prenom)),
                    LOWER(CAST(:recherche AS text))
              ) > 0
        ),

        paiements_valides AS (

            SELECT
                p.id_creance,
                SUM(p.montant_paye) AS total_paye

            FROM paiement p

            INNER JOIN candidates c
                ON c.id_creance = p.id_creance

            WHERE p.id_etablissement = :idEtablissement
              AND p.statut_paiement = 'VALIDE'

            GROUP BY p.id_creance
        ),

        soldes AS (

            SELECT
                c.*,

                COALESCE(c.montant_initial_paye, 0)
                    + COALESCE(p.total_paye, 0) AS montant_paye,

                c.montant_prevu
                    - COALESCE(c.montant_initial_paye, 0)
                    - COALESCE(p.total_paye, 0) AS reste

            FROM candidates c

            LEFT JOIN paiements_valides p
                ON p.id_creance = c.id_creance
        ),

        retards AS (

            SELECT *
            FROM soldes
            WHERE reste > 0
        )
        """;
    @Query(value = SQL_CREANCES_EN_RETARD + """
        SELECT
            id_creance AS "idCreance",
            id_inscription AS "idInscription",
            id_apprenant AS "idApprenant",

            matricule AS "matricule",
            nom AS "nom",
            postnom AS "postnom",
            prenom AS "prenom",

            id_promotion AS "idPromotion",
            libelle_promotion AS "libellePromotion",

            id_frais AS "idFrais",
            libelle_frais AS "libelleFrais",

            periode AS "periode",
            devise AS "devise",

            montant_prevu AS "montantPrevu",
            montant_paye AS "montantPaye",
            reste AS "resteAPayer",

            date_echeance AS "dateEcheance",
            jours_retard AS "joursRetard"

        FROM retards

        ORDER BY date_echeance ASC, id_creance ASC

        LIMIT :taille OFFSET :decalage
        """, nativeQuery = true)
    List<CreanceEnRetardProjection> rechercherCreancesEnRetard(

            @Param("idEtablissement") UUID idEtablissement,
            @Param("idAnneeAcademique") UUID idAnneeAcademique,
            @Param("idPromotion") UUID idPromotion,
            @Param("idNiveau") UUID idNiveau,
            @Param("idFrais") UUID idFrais,
            @Param("devise") String devise,
            @Param("recherche") String recherche,
            @Param("joursRetardMinimum") int joursRetardMinimum,
            @Param("dateReference") LocalDate dateReference,
            @Param("taille") int taille,
            @Param("decalage") long decalage
    );
    @Query(value = SQL_CREANCES_EN_RETARD + """
        SELECT COUNT(*)
        FROM retards
        """, nativeQuery = true)
    long compterCreancesEnRetard(

            @Param("idEtablissement") UUID idEtablissement,
            @Param("idAnneeAcademique") UUID idAnneeAcademique,
            @Param("idPromotion") UUID idPromotion,
            @Param("idNiveau") UUID idNiveau,
            @Param("idFrais") UUID idFrais,
            @Param("devise") String devise,
            @Param("recherche") String recherche,
            @Param("joursRetardMinimum") int joursRetardMinimum,
            @Param("dateReference") LocalDate dateReference
    );
}