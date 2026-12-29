package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Apprenant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApprenantRepository
        extends JpaRepository<Apprenant, UUID> {

    Optional<Apprenant>
        findByEtablissement_IdEtablissementAndMatricule(
            UUID idEtablissement,
            String matricule
        );

    boolean existsByEtablissement_IdEtablissementAndMatricule(
            UUID idEtablissement,
            String matricule
        );
    boolean existsByEtablissement_IdEtablissementAndTelephoneContact(
                UUID idEtablissement,
                String telephoneContact
        );
    List<Apprenant>
        findAllByEtablissement_IdEtablissement(
            UUID idEtablissement
        );

    Optional<Apprenant>
        findByIdApprenantAndEtablissement_IdEtablissement(
            UUID idApprenant,
            UUID idEtablissement
        );
}