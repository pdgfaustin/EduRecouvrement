package com.ko2erattitude.edu_recouvrement_api.security;

import com.ko2erattitude.edu_recouvrement_api.entity.Utilisateur;
import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import com.ko2erattitude.edu_recouvrement_api.repository.UtilisateurRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ContexteFinancierService {

    private final UtilisateurRepository utilisateurRepository;

    public ContexteFinancierService(
            UtilisateurRepository utilisateurRepository
    ) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public Utilisateur utilisateurFinancier() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwt)
                || !jwt.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentification requise."
            );
        }

        UUID idUtilisateur;

        try {
            idUtilisateur = UUID.fromString(
                    jwt.getToken().getSubject()
            );
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new AccessDeniedException(
                    "Identifiant utilisateur invalide."
            );
        }

        Utilisateur utilisateur = utilisateurRepository
                .findById(idUtilisateur)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Utilisateur introuvable."
                        )
                );

        if (!utilisateur.isActif()
                || utilisateur.getEtablissement() == null
                || !utilisateur.getEtablissement().isActif()) {

            throw new AccessDeniedException(
                    "Compte ou établissement désactivé."
            );
        }

        if (utilisateur.getRole() != RoleUtilisateur.ADMIN_ETABLISSEMENT
                && utilisateur.getRole() != RoleUtilisateur.AGENT_FINANCIER) {

            throw new AccessDeniedException(
                    "Accès financier non autorisé."
            );
        }

        return utilisateur;
    }
}