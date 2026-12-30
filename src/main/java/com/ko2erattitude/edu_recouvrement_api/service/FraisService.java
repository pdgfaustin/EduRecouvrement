package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.FraisRepository;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class FraisService {

    private final FraisRepository fraisRepository;
    private final ContexteEtablissementService contexte;

    public FraisService(
            FraisRepository fraisRepository,
            ContexteEtablissementService contexte
    ) {
        this.fraisRepository = fraisRepository;
        this.contexte = contexte;
    }

    @Transactional
    public FraisResponseDTO creer(CreateFraisDTO dto) {

        Etablissement etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        String code = dto.codeFrais()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (fraisRepository
                .existsByEtablissement_IdEtablissementAndCodeFrais(
                        idEtablissement,
                        code
                )) {

            throw new ConflitMetierException(
                    "Le frais " + code
                    + " existe déjà dans votre établissement."
            );
        }

        Frais frais = new Frais(
                etablissement,
                code,
                dto.libelleFrais().trim(),
                dto.description() == null
                        ? null
                        : dto.description().trim()
        );

        try {
            return convertir(
                    fraisRepository.saveAndFlush(frais)
            );
        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Le frais " + code + " existe déjà."
                );
            }

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<FraisResponseDTO> lister() {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        return fraisRepository
                .findAllByEtablissement_IdEtablissementOrderByCodeFraisAsc(
                        idEtablissement
                )
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public FraisResponseDTO modifierEtat(
            UUID idFrais,
            ModifierEtatFraisDTO dto
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        Frais frais = fraisRepository
                .findByIdFraisAndEtablissement_IdEtablissement(
                        idFrais,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Frais introuvable dans votre établissement."
                        )
                );

        frais.setActif(dto.actif());

        return convertir(frais);
    }

    private FraisResponseDTO convertir(Frais frais) {

        return new FraisResponseDTO(
                frais.getIdFrais(),
                frais.getEtablissement().getIdEtablissement(),
                frais.getCodeFrais(),
                frais.getLibelleFrais(),
                frais.getDescription(),
                frais.isActif()
        );
    }
}