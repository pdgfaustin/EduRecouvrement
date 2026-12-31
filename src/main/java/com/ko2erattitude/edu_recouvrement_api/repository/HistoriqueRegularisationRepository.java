package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.HistoriqueRegularisation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HistoriqueRegularisationRepository
        extends JpaRepository<HistoriqueRegularisation, UUID> {

    List<HistoriqueRegularisation>
        findAllByEtablissement_IdEtablissementAndInscription_IdInscriptionOrderByDateEvenementDesc(
            UUID idEtablissement,
            UUID idInscription
    );
}