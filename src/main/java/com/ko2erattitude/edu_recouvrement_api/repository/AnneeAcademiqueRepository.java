package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.AnneeAcademique;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutAnnee;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnneeAcademiqueRepository
        extends JpaRepository<AnneeAcademique, UUID> {

    boolean existsByEtablissement_IdEtablissementAndLibelleAnnee(
            UUID idEtablissement,
            String libelleAnnee
    );

    boolean existsByEtablissement_IdEtablissementAndStatutAnnee(
            UUID idEtablissement,
            StatutAnnee statutAnnee
    );

    Optional<AnneeAcademique> findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
            UUID idAnneeAcademique,
            UUID idEtablissement
    );

    List<AnneeAcademique> findAllByEtablissement_IdEtablissementOrderByDateDebutDesc(
            UUID idEtablissement
    );
}