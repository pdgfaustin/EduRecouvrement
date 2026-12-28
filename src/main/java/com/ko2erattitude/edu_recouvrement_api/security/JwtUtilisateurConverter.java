package com.ko2erattitude.edu_recouvrement_api.security;

import com.ko2erattitude.edu_recouvrement_api.entity.Utilisateur;
import com.ko2erattitude.edu_recouvrement_api.repository.UtilisateurRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.UUID;

@Service
public class JwtUtilisateurConverter {

    private final UtilisateurRepository repository;

    public JwtUtilisateurConverter(
            UtilisateurRepository repository) {

        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public AbstractAuthenticationToken convertir(Jwt jwt) {

        UUID idUtilisateur;

        try {
            idUtilisateur = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw jetonInvalide();
        }

        Utilisateur utilisateur = repository
            .findById(idUtilisateur)
            .orElseThrow(this::jetonInvalide);

        if (!utilisateur.isActif()) {
            throw jetonInvalide();
        }

        if (utilisateur.getEtablissement() != null
                && !utilisateur.getEtablissement().isActif()) {

            throw jetonInvalide();
        }

        if (utilisateur.getApprenant() != null
                && !utilisateur.getApprenant().isActif()) {

            throw jetonInvalide();
        }

        return new JwtAuthenticationToken(
            jwt,
            List.of(
                new SimpleGrantedAuthority(
                    "ROLE_" + utilisateur.getRole().name()
                )
            ),
            idUtilisateur.toString()
        );
    }

    private OAuth2AuthenticationException jetonInvalide() {

        return new OAuth2AuthenticationException(
            new OAuth2Error(
                "invalid_token",
                "Authentification invalide.",
                null
            )
        );
    }
}