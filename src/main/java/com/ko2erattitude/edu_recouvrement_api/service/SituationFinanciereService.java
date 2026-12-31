package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.exception.RessourceIntrouvableException;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteFinancierService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SituationFinanciereService {

    private final InscriptionRepository inscriptionRepository;
    private final CreanceRepository creanceRepository;
    private final SoldeCreanceService soldeCreanceService;
    private final ContexteFinancierService contexteFinancierService;
    private final ApprenantRepository apprenantRepository;
    
    public SituationFinanciereService(
            InscriptionRepository inscriptionRepository,
            CreanceRepository creanceRepository,
            SoldeCreanceService soldeCreanceService,
            ContexteFinancierService contexteFinancierService,
            ApprenantRepository apprenantRepository) {

        this.inscriptionRepository = inscriptionRepository;
        this.creanceRepository = creanceRepository;
        this.soldeCreanceService = soldeCreanceService;
        this.contexteFinancierService = contexteFinancierService;
        this.apprenantRepository = apprenantRepository;
    }

    @Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
    )
    public SituationFinanciereInscriptionDTO consulterInscription(
            UUID idInscription) {

        UUID idEtablissement = contexteFinancierService
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        Inscription inscription = inscriptionRepository
                .findByIdInscriptionAndEtablissement_IdEtablissement(
                        idInscription, idEtablissement)
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Inscription introuvable."));

        List<Creance> creances = creanceRepository
                .findAllByEtablissement_IdEtablissementAndInscription_IdInscriptionOrderByDateEcheanceAsc(
                        idEtablissement, idInscription);

        LocalDate aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Kinshasa"));

        return construireSituationInscription(
                inscription, creances, aujourdHui);
    }

    private SituationFinanciereInscriptionDTO construireSituationInscription(
            Inscription inscription,
            List<Creance> creances,
            LocalDate aujourdHui) {

        List<Creance> creancesActives = creances.stream()
                .filter(c -> c.getStatutCreance() == StatutCreance.ACTIVE)
                .toList();

        long nombreCreancesAnnulees = creances.stream()
                .filter(c -> c.getStatutCreance() == StatutCreance.ANNULEE)
                .count();

        Map<String, List<Creance>> creancesParDevise =
                creancesActives.stream()
                        .collect(Collectors.groupingBy(
                                Creance::getDevise,
                                TreeMap::new,
                                Collectors.toList()));

        List<SoldeDeviseDTO> soldes = creancesParDevise
                .entrySet()
                .stream()
                .map(entry -> calculerSolde(
                        entry.getKey(),
                        entry.getValue(),
                        aujourdHui))
                .toList();

        EtatFinancierInscription etatFinancier =
                determinerEtatFinancier(
                        inscription,
                        creances,
                        soldes);

        Apprenant apprenant = inscription.getApprenant();

        return new SituationFinanciereInscriptionDTO(
                inscription.getIdInscription(),
                apprenant.getIdApprenant(),
                apprenant.getMatricule(),
                apprenant.getNom(),
                apprenant.getPostnom(),
                apprenant.getPrenom(),

                inscription.getAnneeAcademique()
                        .getIdAnneeAcademique(),
                inscription.getAnneeAcademique()
                        .getLibelleAnnee(),

                inscription.getPromotion().getIdPromotion(),
                inscription.getPromotion().getLibellePromotion(),

                inscription.getStatutInscription(),
                etatFinancier,

                creancesActives.size(),
                nombreCreancesAnnulees,

                aujourdHui,
                soldes
        );
    }

    private SoldeDeviseDTO calculerSolde(
            String devise,
            List<Creance> creances,
            LocalDate aujourdHui) {

        BigDecimal montantPrevu = BigDecimal.ZERO;
        BigDecimal montantPaye = BigDecimal.ZERO;
        BigDecimal resteAPayer = BigDecimal.ZERO;
        BigDecimal montantEnRetard = BigDecimal.ZERO;

        long nombreCreancesEnRetard = 0;

        for (Creance creance : creances) {

            BigDecimal paye = soldeCreanceService
                    .calculerMontantPaye(creance);

            BigDecimal reste = soldeCreanceService
                    .calculerResteAPayer(creance, paye);

            montantPrevu = montantPrevu.add(
                    creance.getMontantPrevu());

            montantPaye = montantPaye.add(paye);

            resteAPayer = resteAPayer.add(reste);

            if (creance.getDateEcheance().isBefore(aujourdHui)
                    && reste.signum() > 0) {

                montantEnRetard = montantEnRetard.add(reste);
                nombreCreancesEnRetard++;
            }
        }

        BigDecimal tauxRecouvrement = null;

        if (montantPrevu.signum() > 0) {

            tauxRecouvrement = montantPaye
                    .multiply(BigDecimal.valueOf(100))
                    .divide(montantPrevu, 2, RoundingMode.HALF_UP);
        }

        return new SoldeDeviseDTO(
                devise,
                montantPrevu,
                montantPaye,
                resteAPayer,
                montantEnRetard,
                tauxRecouvrement,
                nombreCreancesEnRetard
        );
    }

    private EtatFinancierInscription determinerEtatFinancier(
            Inscription inscription,
            List<Creance> creances,
            List<SoldeDeviseDTO> soldes) {

        if (soldes.isEmpty()) {

            if (inscription.getStatutInscription()
                    == StatutInscription.ANNULEE
                    || !creances.isEmpty()) {

                return EtatFinancierInscription.NON_EXIGIBLE;
            }

            return EtatFinancierInscription.NON_FACTUREE;
        }

        boolean entierementPayee = soldes.stream()
                .allMatch(s -> s.resteAPayer().signum() == 0);

        if (entierementPayee) {
            return EtatFinancierInscription.PAYEE;
        }

        boolean paiementEffectue = soldes.stream()
                .anyMatch(s -> s.montantPaye().signum() > 0);

        return paiementEffectue
                ? EtatFinancierInscription.PARTIELLEMENT_PAYEE
                : EtatFinancierInscription.IMPAYEE;
    }
    @Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public SituationFinanciereApprenantDTO consulterApprenant(
            UUID idApprenant) {

        UUID idEtablissement = contexteFinancierService
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        Apprenant apprenant = apprenantRepository
                .findByIdApprenantAndEtablissement_IdEtablissement(
                        idApprenant, idEtablissement)
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Apprenant introuvable."));

        LocalDate aujourdHui = LocalDate.now(
                ZoneId.of("Africa/Kinshasa"));

        List<Inscription> inscriptions = inscriptionRepository
                .findAllByEtablissement_IdEtablissementAndApprenant_IdApprenantOrderByDateInscriptionDesc(
                        idEtablissement, idApprenant);

        List<Creance> creances = inscriptions.isEmpty()
                ? List.of()
                : creanceRepository
                    .findAllByEtablissement_IdEtablissementAndInscription_Apprenant_IdApprenantOrderByDateEcheanceAsc(
                            idEtablissement, idApprenant);

        Map<UUID, List<Creance>> creancesParInscription =
                creances.stream()
                        .collect(Collectors.groupingBy(
                                c -> c.getInscription()
                                        .getIdInscription()));

        List<SituationFinanciereInscriptionDTO> situations =
                inscriptions.stream()
                        .sorted(Comparator.comparing(
                                (Inscription i) -> i.getAnneeAcademique()
                                        .getDateDebut()).reversed())
                        .map(inscription ->
                                construireSituationInscription(
                                        inscription,
                                        creancesParInscription.getOrDefault(
                                                inscription.getIdInscription(),
                                                List.of()),
                                        aujourdHui))
                        .toList();

        List<SoldeDeviseDTO> soldesGlobaux =
                calculerSoldesGlobaux(situations);

        long nombreCreancesActives = situations.stream()
                .mapToLong(
                        SituationFinanciereInscriptionDTO::nombreCreancesActives)
                .sum();

        long nombreCreancesAnnulees = situations.stream()
                .mapToLong(
                        SituationFinanciereInscriptionDTO::nombreCreancesAnnulees)
                .sum();

        return new SituationFinanciereApprenantDTO(
                apprenant.getIdApprenant(),
                apprenant.getMatricule(),
                apprenant.getNom(),
                apprenant.getPostnom(),
                apprenant.getPrenom(),

                aujourdHui,

                inscriptions.size(),
                nombreCreancesActives,
                nombreCreancesAnnulees,

                soldesGlobaux,
                situations
        );
    }
private List<SoldeDeviseDTO> calculerSoldesGlobaux(
            List<SituationFinanciereInscriptionDTO> situations) {

        Map<String, List<SoldeDeviseDTO>> soldesParDevise =
                situations.stream()
                        .flatMap(s -> s.soldes().stream())
                        .collect(Collectors.groupingBy(
                                SoldeDeviseDTO::devise,
                                TreeMap::new,
                                Collectors.toList()));

        return soldesParDevise.entrySet()
                .stream()
                .map(entry -> additionnerSoldes(
                        entry.getKey(),
                        entry.getValue()))
                .toList();
    }
private SoldeDeviseDTO additionnerSoldes(
            String devise,
            List<SoldeDeviseDTO> soldes) {

        BigDecimal montantPrevu = BigDecimal.ZERO;
        BigDecimal montantPaye = BigDecimal.ZERO;
        BigDecimal resteAPayer = BigDecimal.ZERO;
        BigDecimal montantEnRetard = BigDecimal.ZERO;

        long nombreCreancesEnRetard = 0;

        for (SoldeDeviseDTO solde : soldes) {

            montantPrevu = montantPrevu.add(
                    solde.montantPrevu());

            montantPaye = montantPaye.add(
                    solde.montantPaye());

            resteAPayer = resteAPayer.add(
                    solde.resteAPayer());

            montantEnRetard = montantEnRetard.add(
                    solde.montantEnRetard());

            nombreCreancesEnRetard +=
                    solde.nombreCreancesEnRetard();
        }

        BigDecimal tauxRecouvrement = null;

        if (montantPrevu.signum() > 0) {

            tauxRecouvrement = montantPaye
                    .multiply(BigDecimal.valueOf(100))
                    .divide(montantPrevu, 2, RoundingMode.HALF_UP);
        }

        return new SoldeDeviseDTO(
                devise,
                montantPrevu,
                montantPaye,
                resteAPayer,
                montantEnRetard,
                tauxRecouvrement,
                nombreCreancesEnRetard
        );
    }
}