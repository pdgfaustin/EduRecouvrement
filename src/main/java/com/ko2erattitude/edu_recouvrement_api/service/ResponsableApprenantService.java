package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.ResponsableApprenant;
import com.ko2erattitude.edu_recouvrement_api.entity.Utilisateur;
import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class ResponsableApprenantService {

    private final ResponsableApprenantRepository repository;
    private final UtilisateurRepository utilisateurRepository;
    private final ApprenantRepository apprenantRepository;
    private final ContexteEtablissementService contexte;

    public ResponsableApprenantService(
            ResponsableApprenantRepository repository,
            UtilisateurRepository utilisateurRepository,
            ApprenantRepository apprenantRepository,
            ContexteEtablissementService contexte) {

        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
        this.apprenantRepository = apprenantRepository;
        this.contexte = contexte;
    }

    @Transactional
    public ResponsableApprenantResponseDTO creer(
            CreateResponsableApprenantDTO dto) {

        var etablissement = contexte.etablissementAdministrateur();

        UUID idEtablissement = etablissement.getIdEtablissement();

        var parent = trouverParent(
                dto.idUtilisateur(),
                idEtablissement
        );

        var apprenant = apprenantRepository
                .findByIdApprenantAndEtablissement_IdEtablissement(
                        dto.idApprenant(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Apprenant introuvable."
                        ));

        if (!parent.isActif() || !apprenant.isActif()) {

            throw new ConflitMetierException(
                    "Le parent ou l'apprenant est désactivé."
            );
        }

        if (repository
                .existsByEtablissement_IdEtablissementAndResponsable_IdUtilisateurAndApprenant_IdApprenant(
                        idEtablissement,
                        dto.idUtilisateur(),
                        dto.idApprenant()
                )) {

            throw new ConflitMetierException(
                    "Cette association existe déjà."
            );
        }

        ResponsableApprenant association =
                new ResponsableApprenant();

        association.setEtablissement(etablissement);
        association.setResponsable(parent);
        association.setApprenant(apprenant);
        association.setLienParente(dto.lienParente());
        association.setActif(true);

        return toResponse(
                repository.saveAndFlush(association)
        );
    }

    @Transactional(readOnly = true)
    public List<ResponsableApprenantResponseDTO> lister(
            UUID idUtilisateur) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        trouverParent(idUtilisateur, idEtablissement);

        return repository
                .findAllByEtablissement_IdEtablissementAndResponsable_IdUtilisateurOrderByDateCreationDesc(
                        idEtablissement,
                        idUtilisateur
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ResponsableApprenantResponseDTO modifierStatut(
            UUID idResponsableApprenant,
            ModifierStatutResponsableDTO dto) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        var association = repository
                .findByIdResponsableApprenantAndEtablissement_IdEtablissement(
                        idResponsableApprenant,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Association introuvable."
                        ));

        if (Boolean.TRUE.equals(dto.actif())
                && (!association.getResponsable().isActif()
                    || !association.getApprenant().isActif())) {

            throw new ConflitMetierException(
                    "Le parent ou l'apprenant est désactivé."
            );
        }

        association.setActif(dto.actif());

        return toResponse(
                repository.saveAndFlush(association)
        );
    }

    private Utilisateur trouverParent(
            UUID idUtilisateur,
            UUID idEtablissement) {

        return utilisateurRepository
                .findByIdUtilisateurAndEtablissement_IdEtablissementAndRoleIn(
                        idUtilisateur,
                        idEtablissement,
                        List.of(RoleUtilisateur.PARENT_TUTEUR)
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Parent ou tuteur introuvable."
                        ));
    }

    private ResponsableApprenantResponseDTO toResponse(
            ResponsableApprenant association) {

        return new ResponsableApprenantResponseDTO(
                association.getIdResponsableApprenant(),
                association.getEtablissement().getIdEtablissement(),
                association.getResponsable().getIdUtilisateur(),
                association.getApprenant().getIdApprenant(),
                association.getLienParente(),
                association.isActif(),
                association.getDateCreation()
        );
    }
}