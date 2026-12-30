package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;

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

    public InscriptionService(
            InscriptionRepository inscriptionRepository,
            ApprenantRepository apprenantRepository,
            AnneeAcademiqueRepository anneeRepository,
            PromotionRepository promotionRepository,
            ContexteEtablissementService contexte,
            CreanceRepository creanceRepository
    ) {
        this.inscriptionRepository = inscriptionRepository;
        this.apprenantRepository = apprenantRepository;
        this.anneeRepository = anneeRepository;
        this.promotionRepository = promotionRepository;
        this.contexte = contexte;
        this.creanceRepository = creanceRepository;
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

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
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

        if (actuel == nouveau) {
            return convertir(inscription);
        }

        if (actuel == StatutInscription.TERMINEE) {
            throw new ConflitMetierException(
                    "Une inscription terminée ne peut plus être modifiée."
            );
        }

        switch (nouveau) {

            case ACTIVE -> verifierConditions(
                    inscription.getApprenant(),
                    inscription.getAnneeAcademique(),
                    inscription.getPromotion()
            );

            case ANNULEE -> {

                if (inscription.getAnneeAcademique()
                        .getStatutAnnee() != StatutAnnee.OUVERTE) {

                    throw new ConflitMetierException(
                            "L'année académique doit être ouverte."
                    );
                }
                if (creanceRepository
                        .existsByEtablissement_IdEtablissementAndInscription_IdInscriptionAndStatutCreance(
                                idEtablissement,
                                idInscription,
                                StatutCreance.ACTIVE
                        )) {

                    throw new ConflitMetierException(
                            "Cette inscription possède des créances actives. Une régularisation financière est nécessaire avant son annulation."
                    );
                }
            }

            case TERMINEE -> {

                if (actuel != StatutInscription.ACTIVE
                        || inscription.getAnneeAcademique()
                        .getStatutAnnee() != StatutAnnee.CLOTUREE) {

                    throw new ConflitMetierException(
                            "Seule une inscription active d'une année clôturée peut être terminée."
                    );
                }
            }
        }

        inscription.setStatutInscription(nouveau);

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
}