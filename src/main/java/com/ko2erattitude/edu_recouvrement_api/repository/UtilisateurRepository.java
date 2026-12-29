package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Utilisateur;
import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UtilisateurRepository
        extends JpaRepository<Utilisateur, UUID> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Utilisateur>
        findAllByEtablissement_IdEtablissement(
            UUID idEtablissement
        );

    Optional<Utilisateur>
        findByIdUtilisateurAndEtablissement_IdEtablissement(
            UUID idUtilisateur,
            UUID idEtablissement
        );

    Optional<Utilisateur>
        findByApprenant_IdApprenantAndEtablissement_IdEtablissement(
            UUID idApprenant,
            UUID idEtablissement
        );
    boolean existsByRole(RoleUtilisateur role);
    boolean existsByApprenant_IdApprenant(UUID idApprenant);
    Page<Utilisateur> findAllByEtablissement_IdEtablissementAndRoleIn(
            UUID idEtablissement,
            Collection<RoleUtilisateur> roles,
            Pageable pageable
    );

    Optional<Utilisateur> findByIdUtilisateurAndEtablissement_IdEtablissementAndRoleIn(
            UUID idUtilisateur,
            UUID idEtablissement,
            Collection<RoleUtilisateur> roles
    );
}