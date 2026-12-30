package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.StatutAnnee;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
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
public class TarificationFraisService {

    private final TarificationFraisRepository tarificationRepository;
    private final FraisRepository fraisRepository;
    private final AnneeAcademiqueRepository anneeRepository;
    private final NiveauRepository niveauRepository;
    private final ContexteEtablissementService contexte;

    public TarificationFraisService(
            TarificationFraisRepository tarificationRepository,
            FraisRepository fraisRepository,
            AnneeAcademiqueRepository anneeRepository,
            NiveauRepository niveauRepository,
            ContexteEtablissementService contexte
    ) {
        this.tarificationRepository = tarificationRepository;
        this.fraisRepository = fraisRepository;
        this.anneeRepository = anneeRepository;
        this.niveauRepository = niveauRepository;
        this.contexte = contexte;
    }

    @Transactional
    public TarificationFraisResponseDTO creer(
            CreateTarificationFraisDTO dto
    ) {

        Etablissement etablissement =
                contexte.etablissementAdministrateur();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        Frais frais = fraisRepository
                .findByIdFraisAndEtablissement_IdEtablissement(
                        dto.idFrais(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Frais introuvable."
                        )
                );

        AnneeAcademique annee = rechercherAnnee(
                dto.idAnneeAcademique(),
                idEtablissement
        );

        Niveau niveau = rechercherNiveau(
                dto.idNiveau(),
                idEtablissement
        );

        verifierConditions(frais, annee, niveau);

        if (tarificationRepository
                .existsByEtablissement_IdEtablissementAndFrais_IdFraisAndAnneeAcademique_IdAnneeAcademiqueAndNiveau_IdNiveau(
                        idEtablissement,
                        dto.idFrais(),
                        dto.idAnneeAcademique(),
                        dto.idNiveau()
                )) {

            throw new ConflitMetierException(
                    "Ce frais est déjà tarifé pour cette année et ce niveau."
            );
        }

        TarificationFrais tarification = new TarificationFrais(
                etablissement,
                frais,
                annee,
                niveau,
                dto.montantPrevu(),
                dto.devise().toUpperCase(Locale.ROOT),
                dto.periodicite()
        );

        try {
            return convertir(
                    tarificationRepository.saveAndFlush(tarification)
            );

        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Cette tarification existe déjà."
                );
            }

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<TarificationFraisResponseDTO> lister(
            UUID idAnneeAcademique,
            UUID idNiveau
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        rechercherAnnee(idAnneeAcademique, idEtablissement);

        List<TarificationFrais> tarifications;

        if (idNiveau == null) {

            tarifications = tarificationRepository
                    .findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademique(
                            idEtablissement,
                            idAnneeAcademique
                    );

        } else {

            rechercherNiveau(idNiveau, idEtablissement);

            tarifications = tarificationRepository
                    .findAllByEtablissement_IdEtablissementAndAnneeAcademique_IdAnneeAcademiqueAndNiveau_IdNiveau(
                            idEtablissement,
                            idAnneeAcademique,
                            idNiveau
                    );
        }

        return tarifications.stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public TarificationFraisResponseDTO modifierEtat(
            UUID idTarificationFrais,
            ModifierEtatTarificationDTO dto
    ) {

        UUID idEtablissement = contexte
                .etablissementAdministrateur()
                .getIdEtablissement();

        TarificationFrais tarification = tarificationRepository
                .findByIdTarificationFraisAndEtablissement_IdEtablissement(
                        idTarificationFrais,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Tarification introuvable."
                        )
                );

        if (tarification.isActif() == dto.actif()) {
            return convertir(tarification);
        }

        if (tarification.getAnneeAcademique()
                .getStatutAnnee() == StatutAnnee.CLOTUREE) {

            throw new ConflitMetierException(
                    "Impossible de modifier une tarification d'une année clôturée."
            );
        }

        if (dto.actif()) {
            verifierConditions(
                    tarification.getFrais(),
                    tarification.getAnneeAcademique(),
                    tarification.getNiveau()
            );
        }

        tarification.setActif(dto.actif());

        return convertir(tarification);
    }

    private void verifierConditions(
            Frais frais,
            AnneeAcademique annee,
            Niveau niveau
    ) {

        if (!frais.isActif()) {
            throw new ConflitMetierException(
                    "Ce frais est désactivé."
            );
        }

        if (!niveau.isActif()) {
            throw new ConflitMetierException(
                    "Ce niveau est désactivé."
            );
        }

        if (annee.getStatutAnnee() == StatutAnnee.CLOTUREE) {
            throw new ConflitMetierException(
                    "Cette année académique est clôturée."
            );
        }
    }

    private AnneeAcademique rechercherAnnee(
            UUID idAnnee,
            UUID idEtablissement
    ) {

        return anneeRepository
                .findByIdAnneeAcademiqueAndEtablissement_IdEtablissement(
                        idAnnee,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Année académique introuvable."
                        )
                );
    }

    private Niveau rechercherNiveau(
            UUID idNiveau,
            UUID idEtablissement
    ) {

        return niveauRepository
                .findByIdNiveauAndEtablissement_IdEtablissement(
                        idNiveau,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Niveau introuvable."
                        )
                );
    }

    private TarificationFraisResponseDTO convertir(
            TarificationFrais tarification
    ) {

        Frais frais = tarification.getFrais();
        AnneeAcademique annee = tarification.getAnneeAcademique();
        Niveau niveau = tarification.getNiveau();

        return new TarificationFraisResponseDTO(
                tarification.getIdTarificationFrais(),
                tarification.getEtablissement().getIdEtablissement(),

                frais.getIdFrais(),
                frais.getCodeFrais(),
                frais.getLibelleFrais(),

                annee.getIdAnneeAcademique(),
                annee.getLibelleAnnee(),

                niveau.getIdNiveau(),
                niveau.getCodeNiveau(),
                niveau.getLibelleNiveau(),

                tarification.getMontantPrevu(),
                tarification.getDevise(),
                tarification.getPeriodicite(),
                tarification.isActif()
        );
    }
}