package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.Apprenant;
import com.ko2erattitude.edu_recouvrement_api.repository.ApprenantRepository;
import com.ko2erattitude.edu_recouvrement_api.exception.ConflitMetierException;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class ApprenantService {

    private final ApprenantRepository repository;
    private final ContexteEtablissementService contexte;

    public ApprenantService(
            ApprenantRepository repository,
            ContexteEtablissementService contexte) {

        this.repository = repository;
        this.contexte = contexte;
    }

    @Transactional
    public ApprenantResponseDTO creer(
            CreateApprenantDTO dto) {

        var etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        String matricule = dto.matricule()
                .strip()
                .toUpperCase(Locale.ROOT);

        if (repository
                .existsByEtablissement_IdEtablissementAndMatricule(
                        idEtablissement,
                        matricule
                )) {

            throw new ConflitMetierException(
                    "Ce matricule est déjà utilisé."
            );
        }

        String telephone = normaliserTelephone(
                dto.telephoneContact()
        );

        if (telephone != null
                && repository
                        .existsByEtablissement_IdEtablissementAndTelephoneContact(
                                idEtablissement,
                                telephone
                        )) {

            throw new ConflitMetierException(
                    "Ce numéro de téléphone est déjà utilisé."
            );
        }
        Apprenant apprenant = new Apprenant();

        apprenant.setEtablissement(etablissement);
        apprenant.setMatricule(matricule);
        apprenant.setNom(dto.nom().strip());
        apprenant.setPostnom(nettoyer(dto.postnom()));
        apprenant.setPrenom(nettoyer(dto.prenom()));
        apprenant.setTelephoneContact(
                telephone
        );
        apprenant.setActif(true);

        return toResponse(
                repository.saveAndFlush(apprenant)
        );
    }

    private String nettoyer(String valeur) {

        return valeur == null || valeur.isBlank()
                ? null
                : valeur.strip();
    }

    private ApprenantResponseDTO toResponse(
            Apprenant apprenant) {

        return new ApprenantResponseDTO(
                apprenant.getIdApprenant(),
                apprenant.getEtablissement()
                        .getIdEtablissement(),
                apprenant.getMatricule(),
                apprenant.getNom(),
                apprenant.getPostnom(),
                apprenant.getPrenom(),
                apprenant.getTelephoneContact(),
                apprenant.isActif()
        );
    }
    private String normaliserTelephone(String telephone) {

        if (telephone == null || telephone.isBlank()) {
            return null;
        }

        String numero = telephone
                .strip()
                .replaceAll("[\\s().-]", "");

        if (!numero.matches("\\+[1-9][0-9]{1,14}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Numéro de téléphone international invalide."
            );
        }

        return numero;
    }
}