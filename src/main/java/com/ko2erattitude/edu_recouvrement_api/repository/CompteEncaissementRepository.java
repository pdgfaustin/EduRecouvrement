package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.CompteEncaissement;
import com.ko2erattitude.edu_recouvrement_api.enums.TypeCompteEncaissement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompteEncaissementRepository
        extends JpaRepository<CompteEncaissement, UUID> {

    Optional<CompteEncaissement>
        findByIdCompteEncaissementAndEtablissement_IdEtablissement(
            UUID idCompteEncaissement,
            UUID idEtablissement
    );

    List<CompteEncaissement>
        findAllByEtablissement_IdEtablissement(
            UUID idEtablissement
    );

    boolean existsByEtablissement_IdEtablissementAndTypeCompteAndNomPrestataireAndReferenceCompteAndDevise(
            UUID idEtablissement,
            TypeCompteEncaissement typeCompte,
            String nomPrestataire,
            String referenceCompte,
            String devise
    );
}