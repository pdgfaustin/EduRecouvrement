package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Promotion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PromotionRepository
        extends JpaRepository<Promotion, UUID> {

    boolean existsByEtablissement_IdEtablissementAndCodePromotion(
            UUID idEtablissement,
            String codePromotion
    );

    List<Promotion>
        findAllByEtablissement_IdEtablissementOrderByCodePromotionAsc(
            UUID idEtablissement
    );

    Optional<Promotion>
        findByIdPromotionAndEtablissement_IdEtablissement(
            UUID idPromotion,
            UUID idEtablissement
    );

    List<Promotion>
        findAllByEtablissement_IdEtablissementAndNiveau_IdNiveauOrderByCodePromotionAsc(
            UUID idEtablissement,
            UUID idNiveau
    );
}