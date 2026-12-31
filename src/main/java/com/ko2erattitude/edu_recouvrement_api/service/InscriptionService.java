package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;

import com.ko2erattitude.edu_recouvrement_api.security.ContexteFinancierService;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;
    private final ApprenantRepository apprenantRepository;
    private final AnneeAcademiqueRepository anneeRepository;
    private final PromotionRepository promotionRepository;
    private final ContexteEtablissementService contexte;
    private final CreanceRepository creanceRepository;
    private final HistoriqueRegularisationRepository historiqueRepository;
    private final SoldeCreanceService soldeService;
    private final ContexteFinancierService contexteFinancier;
    
    public InscriptionService(
            InscriptionRepository inscriptionRepository,
            ApprenantRepository apprenantRepository,
            AnneeAcademiqueRepository anneeRepository,
            PromotionRepository promotionRepository,
            ContexteEtablissementService contexte,
            CreanceRepository creanceRepository,
            HistoriqueRegularisationRepository historiqueRepository,
            SoldeCreanceService soldeService,
            ContexteFinancierService contexteFinancier
    ) {
        this.inscriptionRepository = inscriptionRepository;
        this.apprenantRepository = apprenantRepository;
        this.anneeRepository = anneeRepository;
        this.promotionRepository = promotionRepository;
        this.contexte = contexte;
        this.creanceRepository = creanceRepository;
        this.historiqueRepository = historiqueRepository;
        this.soldeService = soldeService;
        this.contexteFinancier = contexteFinancier;
    }

    @Transactional
    public InscriptionResponseDTO creer(
            CreateInscriptionDTO dto
    ) {

        Etablissement etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        Apprenant apprenant = rechercherApprenant(
                dto.idApprenant(),
                idEtablissement
        );

        AnneeAcademique annee = rechercherAnnee(
                dto.idAnneeAcademique(),
                idEtablissement
        );

        Promotion promotion = rechercherPromotion(
                dto.idPromotion(),
                idEtablissement
        );

        verifierConditions(apprenant, annee, promotion);

        if (inscriptionRepository
                .existsByEtablissement_IdEtablissementAndApprenant_IdApprenantAndAnneeAcademique_IdAnneeAcademique(
                        idEtablissement,
                        dto.idApprenant(),
                        dto.idAnneeAcademique()
                )) {

            throw new ConflitMetierException(
                    "Cet apprenant possède déjà une inscription pour cette année."
            );
        }

        Inscription inscription = new Inscription(
                etablissement,
                apprenant,
                annee,
                promotion,
                LocalDate.now(ZoneId.of("Africa/Kinshasa"))
        );

        try {
            return convertir(
                    inscriptionRepository.saveAndFlush(inscription)
            );
        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Une inscription existe déjà pour cet apprenant et cette année."
                );
            }

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<InscriptionResponseDTO> lister(
            UUID idAnneeAcademique,
            UUID idPromotion
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        rechercherAnnee(idAnneeAcademique, idEtablissement);

        List<Inscription> inscriptions;

        if (idPromotion == null) {

            inscriptions = inscriptionRepository
                    .findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueOrderByDateInscriptionDesc(
                            idEtablissement,
                            idAnneeAcademique
                    );

        } else {

            rechercherPromotion(idPromotion, idEtablissement);

            inscriptions = inscriptionRepository
                    .findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueAndPromotion_IdPromotionOrderByDateInscriptionDesc(
                            idEtablissement,
                            idAnneeAcademique,
                            idPromotion
                    );
        }

        return inscriptions.stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscriptionResponseDTO> historique(
            UUID idApprenant
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        rechercherApprenant(idApprenant, idEtablissement);

        return inscriptionRepository
                .findAllByEtablissement_IdEtablissementAndApprenant_IdApprenantOrderByDateInscriptionDesc(
                        idEtablissement,
                        idApprenant
                )
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public InscriptionResponseDTO modifierStatut(
            UUID idInscription,
            ModifierStatutInscriptionDTO dto
    ) {

        Utilisateur utilisateur =
                contexteFinancier.utilisateurFinancier();

        if (utilisateur.getRole()
                != RoleUtilisateur.ADMIN_ETABLISSEMENT) {

            throw new AccessDeniedException(
                    "Seul l'administrateur peut modifier le statut d'une inscription."
            );
        }

        UUID idEtablissement = utilisateur
                .getEtablissement()
                .getIdEtablissement();

        Inscription inscription = inscriptionRepository
                .rechercherPourModification(
                        idInscription,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Inscription introuvable."
                        )
                );

        StatutInscription actuel =
                inscription.getStatutInscription();

        StatutInscription nouveau =
                dto.statutInscription();

        String motif = dto.motif().trim();

        if (actuel == nouveau) {
            return convertir(inscription);
        }

        if (actuel == StatutInscription.TERMINEE) {

            throw new ConflitMetierException(
                    "Une inscription terminée ne peut plus être modifiée."
            );
        }

        TypeEvenementRegularisation evenement =
                switch (nouveau) {

            case ANNULEE -> {

                if (inscription.getAnneeAcademique()
                        .getStatutAnnee() != StatutAnnee.OUVERTE) {

                    throw new ConflitMetierException(
                            "L'année académique doit être ouverte."
                    );
                }

                List<Creance> creances = creanceRepository
                        .verrouillerParInscription(
                                idEtablissement,
                                idInscription
                        );

                // Vérifier toutes les créances avant toute modification

                for (Creance creance : creances) {

                    if (soldeService.calculerMontantPaye(creance)
                            .signum() > 0) {

                        throw new ConflitMetierException(
                                "Cette inscription comporte des montants réglés. Une régularisation financière préalable est nécessaire."
                        );
                    }
                }

                // Annuler les créances actives

                for (Creance creance : creances) {

                    if (creance.getStatutCreance()
                            == StatutCreance.ACTIVE) {

                        creance.annulerSuiteInscription();

                        enregistrerHistorique(
                                inscription,
                                creance,
                                utilisateur,
                                TypeEvenementRegularisation.ANNULATION_INSCRIPTION,
                                "ACTIVE",
                                "ANNULEE",
                                motif
                        );
                    }
                }

                yield TypeEvenementRegularisation
                        .ANNULATION_INSCRIPTION;
            }

            case ACTIVE -> {

                verifierConditions(
                        inscription.getApprenant(),
                        inscription.getAnneeAcademique(),
                        inscription.getPromotion()
                );

                List<Creance> creances = creanceRepository
                        .verrouillerParInscription(
                                idEtablissement,
                                idInscription
                        );

                // Vérifier les conditions de réactivation

                for (Creance creance : creances) {

                    if (creance.isAnnuleeParInscription()) {

                        if (!creance.getTarificationFrais().isActif()
                                || !creance.getTarificationFrais()
                                        .getFrais().isActif()) {

                            throw new ConflitMetierException(
                                    "Une ancienne tarification est désactivée. Une régularisation préalable est nécessaire."
                            );
                        }

                        if (soldeService.calculerMontantPaye(creance)
                                .signum() > 0) {

                            throw new ConflitMetierException(
                                    "Une créance annulée présente encore des montants réglés."
                            );
                        }
                    }
                }

                // Réactiver uniquement les créances
                // annulées suite à l'annulation de l'inscription

                for (Creance creance : creances) {

                    if (creance.isAnnuleeParInscription()) {

                        creance.reactiverSuiteInscription();

                        enregistrerHistorique(
                                inscription,
                                creance,
                                utilisateur,
                                TypeEvenementRegularisation.REACTIVATION_INSCRIPTION,
                                "ANNULEE",
                                "ACTIVE",
                                motif
                        );
                    }
                }

                yield TypeEvenementRegularisation
                        .REACTIVATION_INSCRIPTION;
            }

            case TERMINEE -> {

                if (actuel != StatutInscription.ACTIVE
                        || inscription.getAnneeAcademique()
                                .getStatutAnnee()
                                != StatutAnnee.CLOTUREE) {

                    throw new ConflitMetierException(
                            "Seule une inscription active d'une année clôturée peut être terminée."
                    );
                }

                // Les créances restent exigibles,
                // indépendamment du statut académique.

                yield TypeEvenementRegularisation
                        .FINALISATION_INSCRIPTION;
            }
        };

        inscription.setStatutInscription(nouveau);

        enregistrerHistorique(
                inscription,
                null,
                utilisateur,
                evenement,
                actuel.name(),
                nouveau.name(),
                motif
        );

        return convertir(inscription);
    }

    private void verifierConditions(
            Apprenant apprenant,
            AnneeAcademique annee,
            Promotion promotion
    ) {

        if (!apprenant.isActif()) {
            throw new ConflitMetierException(
                    "Cet apprenant est désactivé."
            );
        }

        if (annee.getStatutAnnee() != StatutAnnee.OUVERTE) {
            throw new ConflitMetierException(
                    "L'année académique n'est pas ouverte."
            );
        }

        if (!promotion.isActif()) {
            throw new ConflitMetierException(
                    "Cette promotion est désactivée."
            );
        }

        if (!promotion.getNiveau().isActif()) {
            throw new ConflitMetierException(
                    "Le niveau de cette promotion est désactivé."
            );
        }
    }

    private Apprenant rechercherApprenant(
            UUID idApprenant,
            UUID idEtablissement
    ) {

        return apprenantRepository
                .findByIdApprenantAndEtablissement_IdEtablissement(
                        idApprenant,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Apprenant introuvable."
                        )
                );
    }

    private AnneeAcademique rechercherAnnee(
            UUID idAnnee,
            UUID idEtablissement
    ) {

        return anneeRepository
                .findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
                        idAnnee,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Année académique introuvable."
                        )
                );
    }

    private Promotion rechercherPromotion(
            UUID idPromotion,
            UUID idEtablissement
    ) {

        return promotionRepository
                .findByIdPromotionAndEtablissement_IdEtablissement(
                        idPromotion,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Promotion introuvable."
                        )
                );
    }

    private InscriptionResponseDTO convertir(
            Inscription inscription
    ) {

        Apprenant apprenant = inscription.getApprenant();
        AnneeAcademique annee = inscription.getAnneeAcademique();
        Promotion promotion = inscription.getPromotion();

        return new InscriptionResponseDTO(
                inscription.getIdInscription(),
                inscription.getEtablissement().getIdEtablissement(),

                apprenant.getIdApprenant(),
                apprenant.getMatricule(),
                apprenant.getNom(),
                apprenant.getPostnom(),
                apprenant.getPrenom(),

                annee.getIdAnneeAcademique(),
                annee.getLibelleAnnee(),

                promotion.getIdPromotion(),
                promotion.getCodePromotion(),
                promotion.getLibellePromotion(),

                promotion.getNiveau().getIdNiveau(),
                promotion.getNiveau().getCodeNiveau(),

                inscription.getDateInscription(),
                inscription.getStatutInscription()
        );
    }
    private void enregistrerHistorique(
            Inscription inscription,
            Creance creance,
            Utilisateur utilisateur,
            TypeEvenementRegularisation evenement,
            String ancienStatut,
            String nouveauStatut,
            String motif
    ) {

        HistoriqueRegularisation historique =
                new HistoriqueRegularisation(
                        inscription.getEtablissement(),
                        inscription,
                        creance,
                        utilisateur,
                        evenement,
                        ancienStatut,
                        nouveauStatut,
                        motif
                );

        historiqueRepository.save(historique);
    }
    @Transactional(readOnly = true)
    public List<HistoriqueRegularisationResponseDTO>
        listerRegularisations(UUID idInscription) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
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

        return historiqueRepository
                .findAllByEtablissement_IdEtablissementAndInscription_IdInscriptionOrderByDateEvenementDesc(
                        idEtablissement,
                        idInscription
                )
                .stream()
                .map(h -> new HistoriqueRegularisationResponseDTO(

                        h.getIdHistoriqueRegularisation(),

                        h.getInscription().getIdInscription(),

                        h.getCreance() == null
                                ? null
                                : h.getCreance().getIdCreance(),

                        h.getUtilisateur().getIdUtilisateur(),

                        h.getTypeEvenement(),
                        h.getAncienStatut(),
                        h.getNouveauStatut(),
                        h.getMotif(),
                        h.getDateEvenement()
                ))
                .toList();
    }
}