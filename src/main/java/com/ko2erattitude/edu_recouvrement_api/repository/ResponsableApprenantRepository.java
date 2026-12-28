package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.ResponsableApprenant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ResponsableApprenantRepository
        extends JpaRepository<ResponsableApprenant, UUID> {

    boolean existsByEtablissement_IdEtablissementAndResponsable_IdUtilisateurAndApprenant_IdApprenant(
        UUID idEtablissement,
        UUID idUtilisateur,
        UUID idApprenant
    );

    boolean existsByEtablissement_IdEtablissementAndResponsable_IdUtilisateurAndApprenant_IdApprenantAndActifTrue(
        UUID idEtablissement,
        UUID idUtilisateur,
        UUID idApprenant
    );

    List<ResponsableApprenant> findAllByEtablissement_IdEtablissementAndResponsable_IdUtilisateurAndActifTrue(
        UUID idEtablissement,
        UUID idUtilisateur
    );

    List<ResponsableApprenant> findAllByEtablissement_IdEtablissementAndApprenant_IdApprenantAndActifTrue(
        UUID idEtablissement,
        UUID idApprenant
    );
}