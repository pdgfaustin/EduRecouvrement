package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Frais;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FraisRepository
        extends JpaRepository<Frais, UUID> {

    boolean existsByEtablissement_IdEtablissementAndCodeFrais(
            UUID idEtablissement,
            String codeFrais
    );

    List<Frais>
        findAllByEtablissement_IdEtablissementOrderByCodeFraisAsc(
            UUID idEtablissement
    );

    Optional<Frais> findByIdFraisAndEtablissement_IdEtablissement(
            UUID idFrais,
            UUID idEtablissement
    );
}