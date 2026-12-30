package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Creance;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutCreance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreanceRepository
        extends JpaRepository<Creance, UUID> {

    boolean existsByEtablissement_IdEtablissementAndInscription_IdInscriptionAndTarificationFrais_IdTarificationFraisAndPeriode(
            UUID idEtablissement,
            UUID idInscription,
            UUID idTarificationFrais,
            String periode
    );

    Optional<Creance>
        findByIdCreanceAndEtablissement_IdEtablissement(
            UUID idCreance,
            UUID idEtablissement
    );

    List<Creance>
        findAllByEtablissement_IdEtablissementAndInscription_IdInscriptionOrderByDateEcheanceAsc(
            UUID idEtablissement,
            UUID idInscription
    );

    List<Creance>
        findAllByEtablissement_IdEtablissementAndInscription_AnneeAcademique_IdAnneeAcademiqueOrderByDateEcheanceAsc(
            UUID idEtablissement,
            UUID idAnneeAcademique
    );

    boolean existsByEtablissement_IdEtablissementAndTarificationFrais_IdTarificationFrais(
            UUID idEtablissement,
            UUID idTarificationFrais
    );
    boolean existsByEtablissement_IdEtablissementAndInscription_IdInscriptionAndStatutCreance(
            UUID idEtablissement,
            UUID idInscription,
            StatutCreance statutCreance
    );
    
}