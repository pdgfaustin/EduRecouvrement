package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.Utilisateur;
import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdministrationUtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final EtablissementRepository etablissementRepository;
    private final PasswordEncoder passwordEncoder;

    public AdministrationUtilisateurService(
            UtilisateurRepository utilisateurRepository,
            EtablissementRepository etablissementRepository,
            PasswordEncoder passwordEncoder) {

        this.utilisateurRepository = utilisateurRepository;
        this.etablissementRepository = etablissementRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN_PLATEFORME')")
    public UtilisateurResponseDTO creerAdminEtablissement(
            UUID idEtablissement,
            CreateAdminEtablissementDTO dto) {

        var etablissement = etablissementRepository
                .findById(idEtablissement)
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Établissement introuvable."
                        ));

        if (!etablissement.isActif()) {
            throw new ConflitMetierException(
                    "Cet établissement est désactivé."
            );
        }

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (utilisateurRepository.existsByEmail(email)) {
            throw new ConflitMetierException(
                    "Cette adresse mail est déjà utilisée."
            );
        }

        if (dto.password().getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le mot de passe dépasse 72 octets."
            );
        }

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNomComplet(dto.nomComplet().strip());
        utilisateur.setEmail(email);
        utilisateur.setPasswordHash(
                passwordEncoder.encode(dto.password())
        );

        utilisateur.setRole(RoleUtilisateur.ADMIN_ETABLISSEMENT);
        utilisateur.setEtablissement(etablissement);
        utilisateur.setApprenant(null);
        utilisateur.setActif(true);

        utilisateur = utilisateurRepository.saveAndFlush(utilisateur);

        return new UtilisateurResponseDTO(
                utilisateur.getIdUtilisateur(),
                utilisateur.getNomComplet(),
                utilisateur.getEmail(),
                utilisateur.getRole(),
                etablissement.getIdEtablissement(),
                null,
                utilisateur.isActif()
        );
    }
}