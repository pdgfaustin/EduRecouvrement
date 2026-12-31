package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesInscriptionsProjection;
import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.exception.RessourceIntrouvableException;
import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesCreancesProjection;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteFinancierService;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.ko2erattitude.edu_recouvrement_api.enums.GranulariteEncaissement;

import java.util.Locale;
import com.ko2erattitude.edu_recouvrement_api.exception.RequeteInvalideException;

import com.ko2erattitude.edu_recouvrement_api.enums.AxeAnalyseRecouvrement;
import com.ko2erattitude.edu_recouvrement_api.repository.projection.CreanceEnRetardProjection;
import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesEncaissementProjection;
import com.ko2erattitude.edu_recouvrement_api.repository.projection.StatistiquesRecouvrementGroupeProjection;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class TableauBordFinancierService {

    private final AnneeAcademiqueRepository anneeAcademiqueRepository;
    private final InscriptionRepository inscriptionRepository;
    private final CreanceRepository creanceRepository;
    private final ContexteFinancierService contexteFinancierService;
    private final TransactionExterneRepository transactionExterneRepository;

    public TableauBordFinancierService(
            AnneeAcademiqueRepository anneeAcademiqueRepository,
            InscriptionRepository inscriptionRepository,
            CreanceRepository creanceRepository,
            ContexteFinancierService contexteFinancierService,
            TransactionExterneRepository transactionExterneRepository) {

        this.anneeAcademiqueRepository = anneeAcademiqueRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.creanceRepository = creanceRepository;
        this.contexteFinancierService = contexteFinancierService;
        this.transactionExterneRepository=transactionExterneRepository;
    }

    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public TableauBordFinancierDTO consulter(
            UUID idAnneeAcademique) {

        Etablissement etablissement = contexteFinancierService
                .utilisateurFinancier()
                .getEtablissement();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        AnneeAcademique annee = anneeAcademiqueRepository
                .findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
                        idAnneeAcademique, idEtablissement)
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Année académique introuvable."));

        LocalDate aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Kinshasa"));

        StatistiquesInscriptionsProjection inscriptions =
                inscriptionRepository.statistiquesParAnnee(
                        idEtablissement, idAnneeAcademique);

        List<IndicateurRecouvrementDeviseDTO> indicateurs =
                creanceRepository.statistiquesRecouvrementParAnnee(
                                idEtablissement,
                                idAnneeAcademique,
                                aujourdHui)
                        .stream()
                        .map(this::convertir)
                        .toList();

        return new TableauBordFinancierDTO(

                idEtablissement,
                etablissement.getNomEtablissement(),

                annee.getIdAnneeAcademique(),
                annee.getLibelleAnnee(),

                aujourdHui,

                inscriptions.getNombreInscriptions(),
                inscriptions.getNombreInscriptionsActives(),
                inscriptions.getNombreInscriptionsTerminees(),
                inscriptions.getNombreInscriptionsAnnulees(),

                indicateurs.stream()
                        .mapToLong(
                                IndicateurRecouvrementDeviseDTO::nombreCreancesActives)
                        .sum(),

                indicateurs.stream()
                        .mapToLong(
                                IndicateurRecouvrementDeviseDTO::nombreCreancesAnnulees)
                        .sum(),

                indicateurs.stream()
                        .mapToLong(
                                IndicateurRecouvrementDeviseDTO::nombreCreancesSoldees)
                        .sum(),

                indicateurs.stream()
                        .mapToLong(
                                IndicateurRecouvrementDeviseDTO::nombreCreancesEnRetard)
                        .sum(),

                indicateurs
        );
    }

    private IndicateurRecouvrementDeviseDTO convertir(
            StatistiquesCreancesProjection projection) {

        BigDecimal taux = null;

        if (projection.getMontantPrevu().signum() > 0) {

            taux = projection.getMontantPaye()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            projection.getMontantPrevu(),
                            2,
                            RoundingMode.HALF_UP);
        }

        return new IndicateurRecouvrementDeviseDTO(

                projection.getDevise(),

                projection.getNombreCreancesActives(),
                projection.getNombreCreancesAnnulees(),
                projection.getNombreCreancesSoldees(),
                projection.getNombreCreancesEnRetard(),

                projection.getMontantPrevu(),
                projection.getMontantPaye(),
                projection.getResteAPayer(),
                projection.getMontantEnRetard(),

                taux
        );
    }
    @Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public StatistiquesRecouvrementDTO consulterParAxe(
            UUID idAnneeAcademique,
            AxeAnalyseRecouvrement axe) {

        UUID idEtablissement = contexteFinancierService
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        AnneeAcademique annee = anneeAcademiqueRepository
                .findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
                        idAnneeAcademique, idEtablissement)
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Année académique introuvable."));

        LocalDate aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Kinshasa"));

        List<StatistiquesRecouvrementGroupeProjection> statistiques =
                creanceRepository.statistiquesParAxe(
                        idEtablissement,
                        idAnneeAcademique,
                        axe.name(),
                        aujourdHui);

        Map<UUID, List<StatistiquesRecouvrementGroupeProjection>> groupes =
                statistiques.stream()
                        .collect(Collectors.groupingBy(
                                StatistiquesRecouvrementGroupeProjection::getIdGroupe,
                                LinkedHashMap::new,
                                Collectors.toList()));

        List<StatistiquesRecouvrementGroupeDTO> resultats =
                groupes.values()
                        .stream()
                        .map(projections -> {

                            StatistiquesRecouvrementGroupeProjection premier =
                                    projections.getFirst();

                            List<IndicateurRecouvrementDeviseDTO> indicateurs =
                                    projections.stream()
                                            .map(this::convertir)
                                            .toList();

                            return new StatistiquesRecouvrementGroupeDTO(
                                    premier.getIdGroupe(),
                                    premier.getCodeGroupe(),
                                    premier.getLibelleGroupe(),
                                    indicateurs
                            );
                        })
                        .toList();

        return new StatistiquesRecouvrementDTO(
                annee.getIdAnneeAcademique(),
                annee.getLibelleAnnee(),
                axe,
                aujourdHui,
                resultats
        );
    }
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public PageCreancesEnRetardDTO consulterCreancesEnRetard(

            UUID idAnneeAcademique,
            UUID idPromotion,
            UUID idNiveau,
            UUID idFrais,
            String devise,
            String recherche,
            int joursRetardMinimum,
            int page,
            int taille) {

        if (page < 0) {
            throw new RequeteInvalideException(
                    "Le numéro de page doit être positif ou nul.");
        }

        if (taille < 1 || taille > 100) {
            throw new RequeteInvalideException(
                    "La taille doit être comprise entre 1 et 100.");
        }

        if (joursRetardMinimum < 1) {
            throw new RequeteInvalideException(
                    "Le nombre minimum de jours de retard doit être supérieur à zéro.");
        }

        String deviseNormalisee =
                devise == null || devise.isBlank()
                        ? null
                        : devise.strip().toUpperCase(Locale.ROOT);

        if (deviseNormalisee != null
                && !List.of("USD", "CDF").contains(deviseNormalisee)) {

            throw new RequeteInvalideException(
                    "Devise invalide. Valeurs autorisées : USD, CDF.");
        }

        String rechercheNormalisee =
                recherche == null ? "" : recherche.strip();

        if (rechercheNormalisee.length() > 100) {
            throw new RequeteInvalideException(
                    "Le texte de recherche ne peut dépasser 100 caractères.");
        }

        UUID idEtablissement = contexteFinancierService
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        AnneeAcademique annee = anneeAcademiqueRepository
                .findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
                        idAnneeAcademique, idEtablissement)
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Année académique introuvable."));

        LocalDate aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Kinshasa"));

        long decalage = (long) page * taille;

        long totalElements = creanceRepository
                .compterCreancesEnRetard(
                        idEtablissement,
                        idAnneeAcademique,
                        idPromotion,
                        idNiveau,
                        idFrais,
                        deviseNormalisee,
                        rechercheNormalisee,
                        joursRetardMinimum,
                        aujourdHui
                );

        long totalPages = totalElements == 0
                ? 0
                : 1 + (totalElements - 1) / taille;

        List<CreanceEnRetardDTO> contenu = decalage >= totalElements
                ? List.of()
                : creanceRepository.rechercherCreancesEnRetard(
                            idEtablissement,
                            idAnneeAcademique,
                            idPromotion,
                            idNiveau,
                            idFrais,
                            deviseNormalisee,
                            rechercheNormalisee,
                            joursRetardMinimum,
                            aujourdHui,
                            taille,
                            decalage
                    )
                    .stream()
                    .map(this::convertirCreanceEnRetard)
                    .toList();

        return new PageCreancesEnRetardDTO(
                annee.getIdAnneeAcademique(),
                annee.getLibelleAnnee(),

                aujourdHui,

                page,
                taille,

                totalElements,
                totalPages,

                contenu
        );
    }
    private CreanceEnRetardDTO convertirCreanceEnRetard(
            CreanceEnRetardProjection projection) {

        return new CreanceEnRetardDTO(

                projection.getIdCreance(),
                projection.getIdInscription(),
                projection.getIdApprenant(),

                projection.getMatricule(),
                projection.getNom(),
                projection.getPostnom(),
                projection.getPrenom(),

                projection.getIdPromotion(),
                projection.getLibellePromotion(),

                projection.getIdFrais(),
                projection.getLibelleFrais(),

                projection.getPeriode(),
                projection.getDevise(),

                projection.getMontantPrevu(),
                projection.getMontantPaye(),
                projection.getResteAPayer(),

                projection.getDateEcheance(),
                projection.getJoursRetard()
        );
    }
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public BilanEncaissementsDTO consulterEncaissements(
            LocalDate dateDebut,
            LocalDate dateFin,
            GranulariteEncaissement granularite) {

        if (dateDebut == null || dateFin == null) {

            throw new RequeteInvalideException(
                    "Les deux dates sont obligatoires.");
        }

        if (dateFin.isBefore(dateDebut)) {

            throw new RequeteInvalideException(
                    "La date de fin ne peut précéder la date de début.");
        }

        if (ChronoUnit.DAYS.between(dateDebut, dateFin) > 365) {

            throw new RequeteInvalideException(
                    "La période ne peut dépasser 366 jours.");
        }

        UUID idEtablissement = contexteFinancierService
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        ZoneId fuseau = ZoneId.of("Africa/Kinshasa");

        Instant debutInclus = dateDebut
                .atStartOfDay(fuseau)
                .toInstant();

        Instant finExclue = dateFin
                .plusDays(1)
                .atStartOfDay(fuseau)
                .toInstant();

        List<LigneEncaissementDTO> lignes =
                transactionExterneRepository
                        .statistiquesEncaissements(
                                idEtablissement,
                                debutInclus,
                                finExclue,
                                granularite.name())
                        .stream()
                        .map(this::convertirEncaissement)
                        .toList();

        List<LigneEncaissementDTO> totauxParDevise =
                lignes.stream()
                        .filter(l -> l.datePeriode() == null
                                && l.modePaiement() == null)
                        .toList();

        List<LigneEncaissementDTO> totauxParMode =
                lignes.stream()
                        .filter(l -> l.datePeriode() == null
                                && l.modePaiement() != null)
                        .toList();

        List<LigneEncaissementDTO> evolution =
                lignes.stream()
                        .filter(l -> l.datePeriode() != null)
                        .toList();

        return new BilanEncaissementsDTO(
                dateDebut,
                dateFin,
                granularite,

                totauxParDevise,
                totauxParMode,
                evolution
        );
    }
    private LigneEncaissementDTO convertirEncaissement(
            StatistiquesEncaissementProjection projection) {

        return new LigneEncaissementDTO(

                projection.getDatePeriode(),

                projection.getDevise(),
                projection.getModePaiement(),

                projection.getNombreOperations(),

                projection.getMontantBrut(),
                projection.getMontantCommissions(),
                projection.getMontantNet()
        );
    }
}