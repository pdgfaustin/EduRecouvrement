package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteFinancierService;

import java.time.YearMonth;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class CreanceService {

    private final CreanceRepository creanceRepository;
    private final InscriptionRepository inscriptionRepository;
    private final TarificationFraisRepository tarificationRepository;
    private final AnneeAcademiqueRepository anneeRepository;
    private final ContexteEtablissementService contexte;
    private final SoldeCreanceService soldeService;
    private final ContexteFinancierService contexteFinancier;

    public CreanceService(CreanceRepository creanceRepository, 
            InscriptionRepository inscriptionRepository, 
            TarificationFraisRepository tarificationRepository, 
            AnneeAcademiqueRepository anneeRepository, 
            ContexteEtablissementService contexte, 
            SoldeCreanceService soldeService, 
            ContexteFinancierService contexteFinancier) {
        this.creanceRepository = creanceRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.tarificationRepository = tarificationRepository;
        this.anneeRepository = anneeRepository;
        this.contexte = contexte;
        this.soldeService = soldeService;
        this.contexteFinancier = contexteFinancier;
    }

    

    @Transactional
    public GenerationCreancesResponseDTO generer(
            PeriodiciteFrais periodicite,
            GenererCreancesDTO dto
    ) {

        Etablissement etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        Inscription inscription = inscriptionRepository
                .rechercherPourModification(
                        dto.idInscription(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Inscription introuvable."
                        )
                );

        verifierInscription(inscription);

        AnneeAcademique annee =
                inscription.getAnneeAcademique();

        String periode = normaliserPeriode(
                periodicite,
                dto.periode(),
                annee
        );

        UUID idAnneeAcademique =
                annee.getIdAnneeAcademique();

        UUID idNiveau = inscription
                .getPromotion()
                .getNiveau()
                .getIdNiveau();

        List<TarificationFrais> tarifications =
                tarificationRepository
                .findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueAndNiveau_IdNiveauAndActifTrueAndFrais_ActifTrue(
                        idEtablissement,
                        idAnneeAcademique,
                        idNiveau
                )
                .stream()
                .filter(t -> t.getPeriodicite() == periodicite)
                .toList();

        if (tarifications.isEmpty()) {

            throw new ConflitMetierException(
                    "Aucune tarification active de périodicité "
                    + periodicite
                    + " pour cette année et ce niveau."
            );
        }

        List<Creance> nouvellesCreances = new ArrayList<>();

        int nombreExistantes = 0;

        for (TarificationFrais tarification : tarifications) {

            boolean existe = creanceRepository
                    .existsByEtablissement_IdEtablissementAndInscription_IdInscriptionAndTarificationFrais_IdTarificationFraisAndPeriode(
                            idEtablissement,
                            inscription.getIdInscription(),
                            tarification.getIdTarificationFrais(),
                            periode
                    );

            if (existe) {
                nombreExistantes++;
                continue;
            }

            Creance creance = new Creance(
                    etablissement,
                    inscription,
                    tarification,
                    periode,
                    dto.dateEcheance()
            );

            nouvellesCreances.add(creance);
        }

        List<Creance> enregistrees;

        try {

            enregistrees = creanceRepository
                    .saveAllAndFlush(nouvellesCreances);

        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Ces créances ont déjà été générées. Veuillez relancer la demande."
                );
            }

            throw ex;
        }

        return new GenerationCreancesResponseDTO(
                inscription.getIdInscription(),
                periodicite,
                periode,
                tarifications.size(),
                enregistrees.size(),
                nombreExistantes,
                enregistrees.stream()
                        .map(this::convertir)
                        .toList()
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN_ETABLISSEMENT', 'AGENT_FINANCIER')")
    @Transactional(readOnly = true)
    public List<CreanceResponseDTO> listerParInscription(
            UUID idInscription
    ) {

        UUID idEtablissement = contexteFinancier
                                .utilisateurFinancier()
                                .getEtablissement()
                                .getIdEtablissement();

        inscriptionRepository
                .findByIdInscriptionAndEtablissement_IdEtablissement(
                        idInscription,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Inscription introuvable."
                        )
                );

        return creanceRepository
                .findAllByEtablissement_IdEtablissementAndInscription_IdInscriptionOrderByDateEcheanceAsc(
                        idEtablissement,
                        idInscription
                )
                .stream()
                .map(this::convertir)
                .toList();
    }
    @PreAuthorize("hasAnyRole('ADMIN_ETABLISSEMENT', 'AGENT_FINANCIER')")
    @Transactional(readOnly = true)
    public List<CreanceResponseDTO> listerParAnnee(
            UUID idAnneeAcademique
    ) {

        UUID idEtablissement = contexteFinancier
                                .utilisateurFinancier()
                                .getEtablissement()
                                .getIdEtablissement();

        anneeRepository
                .findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
                        idAnneeAcademique,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Année académique introuvable."
                        )
                );

        return creanceRepository
                .findAllByEtablissement_IdEtablissementAndInscription_AnneeAcademique_IdAnneeAcademiqueOrderByDateEcheanceAsc(
                        idEtablissement,
                        idAnneeAcademique
                )
                .stream()
                .map(this::convertir)
                .toList();
    }

    private void verifierInscription(
            Inscription inscription
    ) {

        if (inscription.getStatutInscription()
                != StatutInscription.ACTIVE) {

            throw new ConflitMetierException(
                    "Cette inscription n'est pas active."
            );
        }

        if (inscription.getAnneeAcademique().getStatutAnnee()
                != StatutAnnee.OUVERTE) {

            throw new ConflitMetierException(
                    "L'année académique n'est pas ouverte."
            );
        }

        if (!inscription.getApprenant().isActif()
                || !inscription.getPromotion().isActif()
                || !inscription.getPromotion().getNiveau().isActif()) {

            throw new ConflitMetierException(
                    "L'apprenant, la promotion et le niveau doivent être actifs."
            );
        }
    }

    private CreanceResponseDTO convertir(Creance creance) {

        BigDecimal montantPaye = soldeService.calculerMontantPaye(creance);

        boolean annulee =
                creance.getStatutCreance() == StatutCreance.ANNULEE;

        BigDecimal reste = soldeService.calculerResteAPayer(
                            creance,
                            montantPaye
                    );

        String etatFinancier;

        if (annulee) {
            etatFinancier = "NON_EXIGIBLE";

        } else if (reste.signum() == 0) {
            etatFinancier = "PAYEE";

        } else if (montantPaye.signum() == 0) {
            etatFinancier = "IMPAYEE";

        } else {
            etatFinancier = "PARTIELLEMENT_PAYEE";
        }

        boolean enRetard = !annulee
                && reste.signum() > 0
                && creance.getDateEcheance().isBefore(
                        LocalDate.now(ZoneId.of("Africa/Kinshasa"))
                );

        return new CreanceResponseDTO(
                creance.getIdCreance(),
                creance.getInscription().getIdInscription(),
                creance.getTarificationFrais().getIdTarificationFrais(),

                creance.getTarificationFrais().getFrais().getCodeFrais(),
                creance.getTarificationFrais().getFrais().getLibelleFrais(),
                creance.getPeriode(),

                creance.getMontantPrevu(),
                montantPaye,
                reste,

                creance.getDevise(),
                creance.getDateEcheance(),
                creance.getDateCreation(),

                creance.getStatutCreance(),
                etatFinancier,
                enRetard
        );
    }
    private String normaliserPeriode(
            PeriodiciteFrais periodicite,
            String valeur,
            AnneeAcademique annee
    ) {

        String periode = valeur == null
                ? ""
                : valeur.trim().toUpperCase(Locale.ROOT);

        return switch (periodicite) {

            case ANNUELLE -> {

                if (!periode.isEmpty()
                        && !periode.equals("ANNUELLE")) {

                    throw new RequeteInvalideException(
                            "La période annuelle doit être ANNUELLE."
                    );
                }

                yield "ANNUELLE";
            }

            case SEMESTRIELLE -> {

                if (!periode.matches("S[12]")) {

                    throw new RequeteInvalideException(
                            "La période semestrielle doit être S1 ou S2."
                    );
                }

                yield periode;
            }

            case TRIMESTRIELLE -> {

                if (!periode.matches("T[1-4]")) {

                    throw new RequeteInvalideException(
                            "La période trimestrielle doit être T1, T2, T3 ou T4."
                    );
                }

                yield periode;
            }

            case MENSUELLE -> {

                if (!periode.matches("\\d{4}-(0[1-9]|1[0-2])")) {

                    throw new RequeteInvalideException(
                            "La période mensuelle doit respecter le format AAAA-MM."
                    );
                }

                YearMonth mois = YearMonth.parse(periode);

                YearMonth debut = YearMonth.from(
                        annee.getDateDebut()
                );

                YearMonth fin = YearMonth.from(
                        annee.getDateFin()
                );

                if (mois.isBefore(debut) || mois.isAfter(fin)) {

                    throw new RequeteInvalideException(
                            "Le mois sélectionné est en dehors de l'année académique."
                    );
                }

                yield mois.toString();
            }
        };
    }
    
}