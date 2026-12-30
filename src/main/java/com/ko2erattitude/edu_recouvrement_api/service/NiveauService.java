package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.repository.NiveauRepository;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteEtablissementService;
import com.ko2erattitude.edu_recouvrement_api.exception.ConflitMetierException;
import com.ko2erattitude.edu_recouvrement_api.exception.RessourceIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
public class NiveauService {

    private final NiveauRepository niveauRepository;
    private final ContexteEtablissementService contexte;

    public NiveauService(
            NiveauRepository niveauRepository,
            ContexteEtablissementService contexte
    ) {
        this.niveauRepository = niveauRepository;
        this.contexte = contexte;
    }

    @Transactional
    public NiveauResponseDTO creer(CreateNiveauDTO dto) {

        Etablissement etablissement =
                contexte.etablissementAdministrateur();

        String code = dto.codeNiveau()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (niveauRepository
                .existsByEtablissement_IdEtablissementAndCodeNiveau(
                        etablissement.getIdEtablissement(),
                        code
                )) {

            throw new ConflitMetierException(
                    "Le niveau " + code
                    + " existe déjà dans votre établissement."
            );
        }

        Niveau niveau = new Niveau(
                etablissement,
                code,
                dto.libelleNiveau().trim(),
                dto.ordreNiveau()
        );

        return convertir(niveauRepository.save(niveau));
    }

    @Transactional(readOnly = true)
    public List<NiveauResponseDTO> lister() {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        return niveauRepository
                .findAllByEtablissement_IdEtablissementOrderByOrdreNiveauAscCodeNiveauAsc(
                        idEtablissement
                )
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public NiveauResponseDTO modifierEtat(
            UUID idNiveau,
            ModifierEtatNiveauDTO dto
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        Niveau niveau = niveauRepository
                .findByIdNiveauAndEtablissement_IdEtablissement(
                        idNiveau,
                        idEtablissement
                )
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Niveau introuvable dans votre établissement."
                ));

        niveau.setActif(dto.actif());

        return convertir(niveau);
    }

    private NiveauResponseDTO convertir(Niveau niveau) {

        return new NiveauResponseDTO(
                niveau.getIdNiveau(),
                niveau.getEtablissement().getIdEtablissement(),
                niveau.getCodeNiveau(),
                niveau.getLibelleNiveau(),
                niveau.getOrdreNiveau(),
                niveau.isActif()
        );
    }
}