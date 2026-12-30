package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final NiveauRepository niveauRepository;
    private final ContexteEtablissementService contexte;

    public PromotionService(
            PromotionRepository promotionRepository,
            NiveauRepository niveauRepository,
            ContexteEtablissementService contexte
    ) {
        this.promotionRepository = promotionRepository;
        this.niveauRepository = niveauRepository;
        this.contexte = contexte;
    }

    @Transactional
    public PromotionResponseDTO creer(CreatePromotionDTO dto) {

        Etablissement etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        String code = dto.codePromotion()
                .trim()
                .toUpperCase(Locale.ROOT);

        Niveau niveau = niveauRepository
                .findByIdNiveauAndEtablissement_IdEtablissement(
                        dto.idNiveau(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Niveau introuvable dans votre établissement."
                        )
                );

        if (!niveau.isActif()) {
            throw new ConflitMetierException(
                    "Impossible de créer une promotion sur un niveau désactivé."
            );
        }

        if (promotionRepository
                .existsByEtablissement_IdEtablissementAndCodePromotion(
                        idEtablissement,
                        code
                )) {

            throw new ConflitMetierException(
                    "La promotion " + code
                    + " existe déjà dans votre établissement."
            );
        }

        Promotion promotion = new Promotion(
                etablissement,
                niveau,
                code,
                dto.libellePromotion().trim()
        );

        try {
            return convertir(
                    promotionRepository.saveAndFlush(promotion)
            );
        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "La promotion " + code + " existe déjà."
                );
            }

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<PromotionResponseDTO> lister(UUID idNiveau) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        List<Promotion> promotions;

        if (idNiveau == null) {

            promotions = promotionRepository
                    .findAllByEtablissement_IdEtablissementOrderByCodePromotionAsc(
                            idEtablissement
                    );

        } else {

            niveauRepository
                    .findByIdNiveauAndEtablissement_IdEtablissement(
                            idNiveau,
                            idEtablissement
                    )
                    .orElseThrow(() ->
                            new RessourceIntrouvableException(
                                    "Niveau introuvable."
                            )
                    );

            promotions = promotionRepository
                    .findAllByEtablissement_IdEtablissementAndNiveau_IdNiveauOrderByCodePromotionAsc(
                            idEtablissement,
                            idNiveau
                    );
        }

        return promotions.stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public PromotionResponseDTO modifierEtat(
            UUID idPromotion,
            ModifierEtatPromotionDTO dto
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        Promotion promotion = promotionRepository
                .findByIdPromotionAndEtablissement_IdEtablissement(
                        idPromotion,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Promotion introuvable."
                        )
                );

        if (dto.actif() && !promotion.getNiveau().isActif()) {

            throw new ConflitMetierException(
                    "Impossible d'activer une promotion dont le niveau est désactivé."
            );
        }

        promotion.setActif(dto.actif());

        return convertir(promotion);
    }

    private PromotionResponseDTO convertir(Promotion promotion) {

        return new PromotionResponseDTO(
                promotion.getIdPromotion(),
                promotion.getEtablissement().getIdEtablissement(),
                promotion.getNiveau().getIdNiveau(),
                promotion.getNiveau().getCodeNiveau(),
                promotion.getNiveau().getLibelleNiveau(),
                promotion.getCodePromotion(),
                promotion.getLibellePromotion(),
                promotion.isActif()
        );
    }
}