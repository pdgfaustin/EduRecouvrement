package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.Apprenant;
import com.ko2erattitude.edu_recouvrement_api.entity.Utilisateur;
import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UtilisateurEtablissementService {

    private final UtilisateurRepository utilisateurRepository;
    private final ApprenantRepository apprenantRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurEtablissementService(
            UtilisateurRepository utilisateurRepository,
            ApprenantRepository apprenantRepository,
            PasswordEncoder passwordEncoder) {

        this.utilisateurRepository = utilisateurRepository;
        this.apprenantRepository = apprenantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
    public UtilisateurResponseDTO creer(
            CreateUtilisateurEtablissementDTO dto) {

        // 1. Identification de l'administrateur connecté.

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwt)
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException("Accès interdit.");
        }

        UUID idAdministrateur = UUID.fromString(
                jwt.getToken().getSubject()
        );

        var administrateur = utilisateurRepository
                .findById(idAdministrateur)
                .orElseThrow(() ->
                        new AccessDeniedException("Accès interdit."));

        var etablissement = administrateur.getEtablissement();

        if (!administrateur.isActif()
                || administrateur.getRole()
                        != RoleUtilisateur.ADMIN_ETABLISSEMENT
                || etablissement == null
                || !etablissement.isActif()) {

            throw new AccessDeniedException("Accès interdit.");
        }

        UUID idEtablissement = etablissement.getIdEtablissement();

        // 2. Vérification du rôle à attribuer.

        if (dto.role() != RoleUtilisateur.AGENT_FINANCIER
                && dto.role() != RoleUtilisateur.APPRENANT
                && dto.role() != RoleUtilisateur.PARENT_TUTEUR) {

            throw new AccessDeniedException("Rôle non autorisé.");
        }

        // 3. Vérification de l'adresse mail.

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (utilisateurRepository.existsByEmail(email)) {

            throw new ConflitMetierException(
                    "Cette adresse mail est déjà utilisée."
            );
        }

        // 4. Vérification du mot de passe.

        if (dto.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le mot de passe dépasse 72 octets."
            );
        }

        // 5. Association éventuelle à un apprenant.

        Apprenant apprenant = null;

        if (dto.role() == RoleUtilisateur.APPRENANT) {

            if (dto.idApprenant() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "L'identifiant de l'apprenant est obligatoire."
                );
            }

            apprenant = apprenantRepository
                    .findByIdApprenantAndEtablissement_IdEtablissement(
                            dto.idApprenant(),
                            idEtablissement
                    )
                    .orElseThrow(() ->
                            new RessourceIntrouvableException(
                                    "Apprenant introuvable."
                            ));

            if (!apprenant.isActif()) {
                throw new ConflitMetierException(
                        "Cet apprenant est désactivé."
                );
            }

            if (utilisateurRepository
                    .existsByApprenant_IdApprenant(dto.idApprenant())) {

                throw new ConflitMetierException(
                        "Cet apprenant possède déjà un compte."
                );
            }

        } else if (dto.idApprenant() != null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ce rôle ne permet pas une association directe."
            );
        }

        // 6. Création du compte utilisateur.

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNomComplet(dto.nomComplet().strip());
        utilisateur.setEmail(email);
        utilisateur.setPasswordHash(
                passwordEncoder.encode(dto.password())
        );
        utilisateur.setRole(dto.role());
        utilisateur.setEtablissement(etablissement);
        utilisateur.setApprenant(apprenant);
        utilisateur.setActif(true);

        utilisateur = utilisateurRepository.saveAndFlush(utilisateur);

        return new UtilisateurResponseDTO(
                utilisateur.getIdUtilisateur(),
                utilisateur.getNomComplet(),
                utilisateur.getEmail(),
                utilisateur.getRole(),
                idEtablissement,
                apprenant == null
                        ? null
                        : apprenant.getIdApprenant(),
                utilisateur.isActif()
        );
    }
    private static final List<RoleUtilisateur> ROLES_ADMINISTRABLES =
        List.of(
                RoleUtilisateur.AGENT_FINANCIER,
                RoleUtilisateur.APPRENANT,
                RoleUtilisateur.PARENT_TUTEUR
        );
    private Utilisateur administrateurConnecte() {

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

        var utilisateur = utilisateurRepository
                .findById(idUtilisateur)
                .orElseThrow(() ->
                        new AccessDeniedException("Accès interdit."));

        if (!utilisateur.isActif()
                || utilisateur.getRole()
                        != RoleUtilisateur.ADMIN_ETABLISSEMENT
                || utilisateur.getEtablissement() == null
                || !utilisateur.getEtablissement().isActif()) {

            throw new AccessDeniedException("Accès interdit.");
        }

        return utilisateur;
    }
    private UtilisateurResponseDTO toResponse(Utilisateur utilisateur) {

        return new UtilisateurResponseDTO(
                utilisateur.getIdUtilisateur(),
                utilisateur.getNomComplet(),
                utilisateur.getEmail(),
                utilisateur.getRole(),

                utilisateur.getEtablissement()
                        .getIdEtablissement(),

                utilisateur.getApprenant() == null
                        ? null
                        : utilisateur.getApprenant().getIdApprenant(),

                utilisateur.isActif()
        );
    }
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
    public PageUtilisateursDTO lister(int page, int size) {

        var administrateur = administrateurConnecte();

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Paramètres de pagination invalides."
            );
        }

        UUID idEtablissement = administrateur
                .getEtablissement()
                .getIdEtablissement();

        var pageable = PageRequest.of(
                page,
                size,
                Sort.by("nomComplet").ascending()
                        .and(Sort.by("idUtilisateur"))
        );

        var resultat = utilisateurRepository
                .findAllByEtablissement_IdEtablissementAndRoleIn(
                        idEtablissement,
                        ROLES_ADMINISTRABLES,
                        pageable
                );

        return new PageUtilisateursDTO(
                resultat.getContent()
                        .stream()
                        .map(this::toResponse)
                        .toList(),

                resultat.getNumber(),
                resultat.getSize(),
                resultat.getTotalElements(),
                resultat.getTotalPages()
        );
    }
    @Transactional
    @PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
    public UtilisateurResponseDTO modifierStatut(
            UUID idUtilisateur,
            ModifierStatutUtilisateurDTO dto) {

        var administrateur = administrateurConnecte();

        UUID idEtablissement = administrateur
                .getEtablissement()
                .getIdEtablissement();

        var utilisateur = utilisateurRepository
                .findByIdUtilisateurAndEtablissement_IdEtablissementAndRoleIn(
                        idUtilisateur,
                        idEtablissement,
                        ROLES_ADMINISTRABLES
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Utilisateur introuvable."
                        ));

        if (Boolean.TRUE.equals(dto.actif())
                && utilisateur.getRole() == RoleUtilisateur.APPRENANT
                && (utilisateur.getApprenant() == null
                    || !utilisateur.getApprenant().isActif())) {

            throw new ConflitMetierException(
                    "La fiche apprenant est désactivée ou inexistante."
            );
        }

        utilisateur.setActif(dto.actif());

        return toResponse(
                utilisateurRepository.saveAndFlush(utilisateur)
        );
    }
}