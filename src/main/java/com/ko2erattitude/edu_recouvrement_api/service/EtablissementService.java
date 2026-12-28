package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.Etablissement;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.EtablissementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class EtablissementService {

    private final EtablissementRepository repository;

    public EtablissementService(
            EtablissementRepository repository) {
        this.repository = repository;
    }

    // Création
    @Transactional
    public EtablissementResponseDTO creer(
            EtablissementRequestDTO dto) {

        String code = dto.codeEtablissement()
            .strip()
            .toUpperCase(Locale.ROOT);

        if (repository.existsByCodeEtablissement(code)) {
            throw new ConflitMetierException(
                "Ce code établissement existe déjà."
            );
        }

        Etablissement etablissement = new Etablissement();

        etablissement.setCodeEtablissement(code);
        etablissement.setNomEtablissement(dto.nomEtablissement());
        etablissement.setAdresse(dto.adresse());
        etablissement.setTelephone(dto.telephone());
        etablissement.setEmail(dto.email());
        etablissement.setDevise(dto.devise());
        verifierCoordonnees(
            dto.email(),
            dto.telephone(),
            null
        );
        return toDTO(repository.saveAndFlush(etablissement));
    }

    // Liste des établissements
    public List<EtablissementResponseDTO> lister(
            boolean actifsSeulement) {

        List<Etablissement> etablissements = actifsSeulement
            ? repository.findByActifTrue()
            : repository.findAll();

        return etablissements.stream()
            .map(this::toDTO)
            .toList();
    }

    // Recherche par identifiant
    public EtablissementResponseDTO rechercher(UUID id) {
        return toDTO(trouverParId(id));
    }

    // Modification
    @Transactional
    public EtablissementResponseDTO modifier(
            UUID id, EtablissementUpdateDTO dto) {

        Etablissement etablissement = trouverParId(id);
        verifierCoordonnees(
            dto.email(),
            dto.telephone(),
            id
        );
        etablissement.setNomEtablissement(dto.nomEtablissement());
        etablissement.setAdresse(dto.adresse());
        etablissement.setTelephone(dto.telephone());
        etablissement.setEmail(dto.email());

        return toDTO(repository.save(etablissement));
    }

    // Activation et désactivation
    @Transactional
    public EtablissementResponseDTO changerStatut(
            UUID id, boolean actif) {

        Etablissement etablissement = trouverParId(id);

        etablissement.setActif(actif);

        return toDTO(repository.save(etablissement));
    }

    // Méthode interne de recherche
    private Etablissement trouverParId(UUID id) {

        return repository.findById(id)
            .orElseThrow(() -> new RessourceIntrouvableException(
                "Établissement introuvable : " + id
            ));
    }

    // Conversion Entity vers DTO
    private EtablissementResponseDTO toDTO(
            Etablissement e) {

        return new EtablissementResponseDTO(
            e.getIdEtablissement(),
            e.getCodeEtablissement(),
            e.getNomEtablissement(),
            e.getAdresse(),
            e.getTelephone(),
            e.getEmail(),
            e.getDevise(),
            e.isActif(),
            e.getDateCreation()
        );
    }
    private void verifierCoordonnees(
            String email, String telephone, UUID id) {

        if (email != null && !email.isBlank()) {

            String emailNormalise =
                email.strip().toLowerCase(Locale.ROOT);

            boolean existe = id == null
                ? repository.existsByEmail(emailNormalise)
                : repository.existsByEmailAndIdEtablissementNot(
                    emailNormalise, id
                );

            if (existe) {
                throw new ConflitMetierException(
                    "Cette adresse email est déjà utilisée."
                );
            }
        }

        if (telephone != null && !telephone.isBlank()) {

            String telephoneNormalise = telephone.strip();

            boolean existe = id == null
                ? repository.existsByTelephone(telephoneNormalise)
                : repository.existsByTelephoneAndIdEtablissementNot(
                    telephoneNormalise, id
                );

            if (existe) {
                throw new ConflitMetierException(
                    "Ce numéro de téléphone est déjà utilisé."
                );
            }
        }
    }
}