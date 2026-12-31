package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.CompteEncaissementRepository;
import com.ko2erattitude.edu_recouvrement_api.security.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class CompteEncaissementService {

    private final CompteEncaissementRepository compteRepository;
    private final ContexteEtablissementService contexte;
    private final ContexteFinancierService contexteFinancier;

    public CompteEncaissementService(
            CompteEncaissementRepository compteRepository,
            ContexteEtablissementService contexte,
            ContexteFinancierService contexteFinancier
    ) {
        this.compteRepository = compteRepository;
        this.contexte = contexte;
        this.contexteFinancier = contexteFinancier;
    }

    @Transactional
    public CompteEncaissementResponseDTO creer(
            CreateCompteEncaissementDTO dto
    ) {

        Etablissement etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        String prestataire = dto.nomPrestataire()
                .trim()
                .toUpperCase(Locale.ROOT);

        String reference = dto.referenceCompte()
                .trim()
                .toUpperCase(Locale.ROOT);

        String devise = dto.devise()
                .toUpperCase(Locale.ROOT);

        if (dto.typeCompte()
                == TypeCompteEncaissement.MOBILE_MONEY

                && !reference.matches("^\\+[1-9][0-9]{7,14}$")) {

            throw new RequeteInvalideException(
                    "Le numéro Mobile Money doit être au format international, par exemple +243XXXXXXXXX."
            );
        }

        boolean existe = compteRepository
                .existsByEtablissement_IdEtablissementAndTypeCompteAndNomPrestataireAndReferenceCompteAndDevise(
                        idEtablissement,
                        dto.typeCompte(),
                        prestataire,
                        reference,
                        devise
                );

        if (existe) {

            throw new ConflitMetierException(
                    "Ce compte d'encaissement existe déjà."
            );
        }

        CompteEncaissement compte = new CompteEncaissement(
                etablissement,
                dto.typeCompte(),
                prestataire,
                dto.intituleCompte().trim(),
                reference,

                dto.codeMarchand() == null
                        || dto.codeMarchand().isBlank()
                        ? null
                        : dto.codeMarchand().trim(),

                devise
        );

        try {
            return convertir(
                    compteRepository.saveAndFlush(compte)
            );

        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Ce compte d'encaissement existe déjà."
                );
            }

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN_ETABLISSEMENT', 'AGENT_FINANCIER')")
    public List<CompteEncaissementResponseDTO> lister() {

        UUID idEtablissement = contexteFinancier
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        return compteRepository
                .findAllByEtablissement_IdEtablissement(
                        idEtablissement
                )
                .stream()
                .sorted(
                        Comparator.comparing(
                                CompteEncaissement::getNomPrestataire
                        )
                        .thenComparing(
                                CompteEncaissement::getDevise
                        )
                )
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public CompteEncaissementResponseDTO modifierEtat(
            UUID idCompteEncaissement,
            ModifierEtatCompteEncaissementDTO dto
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        CompteEncaissement compte = compteRepository
                .findByIdCompteEncaissementAndEtablissement_IdEtablissement(
                        idCompteEncaissement,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Compte d'encaissement introuvable."
                        )
                );

        compte.setActif(dto.actif());

        return convertir(compte);
    }

    private CompteEncaissementResponseDTO convertir(
            CompteEncaissement compte
    ) {

        return new CompteEncaissementResponseDTO(
                compte.getIdCompteEncaissement(),
                compte.getEtablissement().getIdEtablissement(),
                compte.getTypeCompte(),
                compte.getNomPrestataire(),
                compte.getIntituleCompte(),
                compte.getReferenceCompte(),
                compte.getCodeMarchand(),
                compte.getDevise(),
                compte.isActif()
        );
    }
}