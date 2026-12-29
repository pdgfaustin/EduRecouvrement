package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.AnneeAcademique;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutAnnee;
import com.ko2erattitude.edu_recouvrement_api.repository.AnneeAcademiqueRepository;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class AnneeAcademiqueService {

    private final AnneeAcademiqueRepository repository;
    private final ContexteEtablissementService contexte;

    public AnneeAcademiqueService(
            AnneeAcademiqueRepository repository,
            ContexteEtablissementService contexte) {

        this.repository = repository;
        this.contexte = contexte;
    }

    @Transactional
    public AnneeAcademiqueResponseDTO creer(
            CreateAnneeAcademiqueDTO dto) {

        var etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        String libelle = dto.libelleAnnee()
                .strip()
                .toUpperCase(Locale.ROOT);

        if (!dto.dateFin().isAfter(dto.dateDebut())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de fin doit être postérieure à la date de début."
            );
        }

        if (repository
                .existsByEtablissement_IdEtablissementAndLibelleAnnee(
                        idEtablissement,
                        libelle
                )) {

            throw new ConflitMetierException(
                    "Cette année académique existe déjà."
            );
        }

        AnneeAcademique annee = new AnneeAcademique();

        annee.setEtablissement(etablissement);
        annee.setLibelleAnnee(libelle);
        annee.setDateDebut(dto.dateDebut());
        annee.setDateFin(dto.dateFin());
        annee.setStatutAnnee(StatutAnnee.EN_PREPARATION);

        return toResponse(
                repository.saveAndFlush(annee)
        );
    }

    @Transactional(readOnly = true)
    public List<AnneeAcademiqueResponseDTO> lister() {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        return repository
                .findAllByEtablissement_IdEtablissementOrderByDateDebutDesc(
                        idEtablissement
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AnneeAcademiqueResponseDTO modifierStatut(
            UUID idAnneeAcademique,
            ModifierStatutAnneeDTO dto) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        var annee = repository
                .findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
                        idAnneeAcademique,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Année académique introuvable."
                        ));

        StatutAnnee ancienStatut = annee.getStatutAnnee();
        StatutAnnee nouveauStatut = dto.statutAnnee();

        if (ancienStatut == nouveauStatut) {
            return toResponse(annee);
        }

        if (ancienStatut == StatutAnnee.EN_PREPARATION
                && nouveauStatut == StatutAnnee.OUVERTE) {

            if (repository
                    .existsByEtablissement_IdEtablissementAndStatutAnnee(
                            idEtablissement,
                            StatutAnnee.OUVERTE
                    )) {

                throw new ConflitMetierException(
                        "Une autre année académique est déjà ouverte."
                );
            }

        } else if (!(ancienStatut == StatutAnnee.OUVERTE
                && nouveauStatut == StatutAnnee.CLOTUREE)) {

            throw new ConflitMetierException(
                    "Transition de statut non autorisée."
            );
        }

        annee.setStatutAnnee(nouveauStatut);

        return toResponse(
                repository.saveAndFlush(annee)
        );
    }

    private AnneeAcademiqueResponseDTO toResponse(
            AnneeAcademique annee) {

        return new AnneeAcademiqueResponseDTO(
                annee.getIdAnneeAcademique(),
                annee.getEtablissement().getIdEtablissement(),
                annee.getLibelleAnnee(),
                annee.getDateDebut(),
                annee.getDateFin(),
                annee.getStatutAnnee()
        );
    }
}