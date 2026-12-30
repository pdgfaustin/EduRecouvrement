package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.TarificationFrais;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TarificationFraisRepository
        extends JpaRepository<TarificationFrais, UUID> {

    boolean existsByEtablissement_IdEtablissementAndFrais_IdFraisAndAnneeAcademique_IdAnneeAcademiqueAndNiveau_IdNiveau(
            UUID idEtablissement,
            UUID idFrais,
            UUID idAnneeAcademique,
            UUID idNiveau
    );

    Optional<TarificationFrais>
        findByIdTarificationFraisAndEtablissement_IdEtablissement(
            UUID idTarificationFrais,
            UUID idEtablissement
    );

    List<TarificationFrais>
        findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademique(
            UUID idEtablissement,
            UUID idAnneeAcademique
    );

    List<TarificationFrais>
        findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueAndNiveau_IdNiveau(
            UUID idEtablissement,
            UUID idAnneeAcademique,
            UUID idNiveau
    );

    List<TarificationFrais>
        findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueAndNiveau_IdNiveauAndActifTrueAndFrais_ActifTrue(
            UUID idEtablissement,
            UUID idAnneeAcademique,
            UUID idNiveau
    );
}