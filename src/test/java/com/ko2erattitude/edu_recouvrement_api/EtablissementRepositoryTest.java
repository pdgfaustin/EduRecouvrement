package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.Etablissement;
import com.ko2erattitude.edu_recouvrement_api.enums.Devise;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

/**
 *
 * @author Faustin PADINGANYI
 */
@SpringBootTest
@Transactional
public class EtablissementRepositoryTest {
    @Autowired
    private EtablissementRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void enregistrerEtablissement() {

        Etablissement etablissement = new Etablissement();

        etablissement.setCodeEtablissement("demo-001");
        etablissement.setNomEtablissement("Complexe scolaire Démo");
        etablissement.setAdresse("Kinshasa, RDC");
        etablissement.setEmail(
            "test-" + java.util.UUID.randomUUID() + "@example.com"
        );
        etablissement.setDevise(Devise.USD);

        Etablissement saved = repository.saveAndFlush(etablissement);

        assertThat(saved.getIdEtablissement()).isNotNull();
        assertThat(saved.getDateCreation()).isNotNull();
        assertThat(saved.getCodeEtablissement()).isEqualTo("DEMO-001");
        assertThat(saved.isActif()).isTrue();

        entityManager.clear();

        assertThat(repository.findByCodeEtablissement("DEMO-001"))
            .isPresent();
    }

    @Test
    void refuserCodeEtablissementDuplique() {

        Etablissement premier = new Etablissement();

        premier.setCodeEtablissement("DEMO-002");
        premier.setNomEtablissement("Premier établissement");
        premier.setDevise(Devise.USD);

        repository.saveAndFlush(premier);

        Etablissement second = new Etablissement();

        second.setCodeEtablissement("DEMO-002");
        second.setNomEtablissement("Deuxième établissement");
        second.setDevise(Devise.CDF);

        assertThatThrownBy(() -> repository.saveAndFlush(second))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}
