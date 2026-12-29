package com.ko2erattitude.edu_recouvrement_api.security;

import com.ko2erattitude.edu_recouvrement_api.entity.Etablissement;
import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import com.ko2erattitude.edu_recouvrement_api.repository.UtilisateurRepository;

import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContexteEtablissementService {

    private final UtilisateurRepository repository;

    public ContexteEtablissementService(
            UtilisateurRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Etablissement etablissementAdministrateur() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwt)
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException("Accès interdit.");
        }

        UUID idUtilisateur = UUID.fromString(
                jwt.getToken().getSubject()
        );

        var utilisateur = repository.findById(idUtilisateur)
                .orElseThrow(() ->
                        new AccessDeniedException("Accès interdit."));

        if (!utilisateur.isActif()
                || utilisateur.getRole()
                        != RoleUtilisateur.ADMIN_ETABLISSEMENT
                || utilisateur.getEtablissement() == null
                || !utilisateur.getEtablissement().isActif()) {

            throw new AccessDeniedException("Accès interdit.");
        }

        return utilisateur.getEtablissement();
    }
}