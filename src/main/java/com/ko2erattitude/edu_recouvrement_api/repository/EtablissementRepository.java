package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Etablissement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
/**
 * 
 * @author Faustin PADINGANYI
 */
public interface EtablissementRepository
        extends JpaRepository<Etablissement, UUID> {

    Optional<Etablissement> findByCodeEtablissement(
        String codeEtablissement
    );

    boolean existsByCodeEtablissement(
        String codeEtablissement
    );

    List<Etablissement> findByActifTrue();
    boolean existsByEmail(String email);

    boolean existsByTelephone(String telephone);

    boolean existsByEmailAndIdEtablissementNot(
        String email, UUID idEtablissement
    );

    boolean existsByTelephoneAndIdEtablissementNot(
        String telephone, UUID idEtablissement
    );
}