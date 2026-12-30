package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Niveau;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NiveauRepository
        extends JpaRepository<Niveau, UUID> {

    public boolean existsByEtablissement_IdEtablissementAndCodeNiveau(
            UUID idEtablissement,
            String codeNiveau
    );

    List<Niveau>
        findAllByEtablissement_IdEtablissementOrderByOrdreNiveauAscCodeNiveauAsc(
            UUID idEtablissement
    );

    Optional<Niveau> findByIdNiveauAndEtablissement_IdEtablissement(
            UUID idNiveau,
            UUID idEtablissement
    );
}