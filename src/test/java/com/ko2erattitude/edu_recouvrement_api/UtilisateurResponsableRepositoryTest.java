package com.ko2erattitude.edu_recouvrement_api.repository;

import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class UtilisateurResponsableRepositoryTest {

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private ApprenantRepository apprenantRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ResponsableApprenantRepository responsableRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String MOT_DE_PASSE_TEST =
        "EduTest#2026!";

    // 1. Administrateur de la plateforme

    @Test
    void enregistrerAdministrateurPlateforme() {

        Utilisateur utilisateur = creerUtilisateur(
            RoleUtilisateur.ADMIN_PLATEFORME,
            null,
            null
        );

        assertThat(utilisateur.getIdUtilisateur()).isNotNull();

        assertThat(utilisateur.getEtablissement()).isNull();

        assertThat(utilisateur.getPasswordHash())
            .isNotEqualTo(MOT_DE_PASSE_TEST);

        assertThat(passwordEncoder.matches(
            MOT_DE_PASSE_TEST,
            utilisateur.getPasswordHash()
        )).isTrue();
    }

    // 2. Compte apprenant valide

    @Test
    void enregistrerCompteApprenant() {

        Etablissement etablissement = creerEtablissement();
        Apprenant apprenant = creerApprenant(etablissement);

        Utilisateur utilisateur = creerUtilisateur(
            RoleUtilisateur.APPRENANT,
            etablissement,
            apprenant
        );

        assertThat(utilisateur.getIdUtilisateur()).isNotNull();

        assertThat(utilisateur.getApprenant().getIdApprenant())
            .isEqualTo(apprenant.getIdApprenant());
    }

    // 3. Apprenant sans rattachement

    @Test
    void refuserCompteApprenantSansRattachement() {

        Etablissement etablissement = creerEtablissement();

        assertThatThrownBy(() -> creerUtilisateur(
            RoleUtilisateur.APPRENANT,
            etablissement,
            null
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    // 4. Rattachement à un autre établissement

    @Test
    void refuserCompteApprenantInterEtablissement() {

        Etablissement etablissementA = creerEtablissement();
        Etablissement etablissementB = creerEtablissement();

        Apprenant apprenant = creerApprenant(etablissementA);

        assertThatThrownBy(() -> creerUtilisateur(
            RoleUtilisateur.APPRENANT,
            etablissementB,
            apprenant
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    // 5. Deux comptes pour un même apprenant

    @Test
    void refuserDeuxComptesPourUnApprenant() {

        Etablissement etablissement = creerEtablissement();
        Apprenant apprenant = creerApprenant(etablissement);

        creerUtilisateur(
            RoleUtilisateur.APPRENANT,
            etablissement,
            apprenant
        );

        assertThatThrownBy(() -> creerUtilisateur(
            RoleUtilisateur.APPRENANT,
            etablissement,
            apprenant
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    // 6. Un parent ayant plusieurs apprenants

    @Test
    void autoriserParentAvecPlusieursApprenants() {

        Etablissement etablissement = creerEtablissement();

        Apprenant apprenantA = creerApprenant(etablissement);
        Apprenant apprenantB = creerApprenant(etablissement);

        Utilisateur parent = creerUtilisateur(
            RoleUtilisateur.PARENT_TUTEUR,
            etablissement,
            null
        );

        creerResponsabilite(
            etablissement, parent, apprenantA
        );

        creerResponsabilite(
            etablissement, parent, apprenantB
        );

        assertThat(
            responsableRepository
                .findAllByEtablissement_IdEtablissementAndResponsable_IdUtilisateurAndActifTrue(
                    etablissement.getIdEtablissement(),
                    parent.getIdUtilisateur()
                )
        ).hasSize(2);
    }

    // 7. Responsable ayant un rôle incorrect

    @Test
    void refuserResponsableAvecRoleIncorrect() {

        Etablissement etablissement = creerEtablissement();
        Apprenant apprenant = creerApprenant(etablissement);

        Utilisateur agent = creerUtilisateur(
            RoleUtilisateur.AGENT_FINANCIER,
            etablissement,
            null
        );

        assertThatThrownBy(() -> creerResponsabilite(
            etablissement, agent, apprenant
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    // 8. Responsable d'un autre établissement

    @Test
    void refuserResponsabiliteInterEtablissement() {

        Etablissement etablissementA = creerEtablissement();
        Etablissement etablissementB = creerEtablissement();

        Apprenant apprenant = creerApprenant(etablissementB);

        Utilisateur parent = creerUtilisateur(
            RoleUtilisateur.PARENT_TUTEUR,
            etablissementA,
            null
        );

        assertThatThrownBy(() -> creerResponsabilite(
            etablissementA, parent, apprenant
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    // 9. Association parent-apprenant dupliquée

    @Test
    void refuserResponsabiliteDupliquee() {

        Etablissement etablissement = creerEtablissement();
        Apprenant apprenant = creerApprenant(etablissement);

        Utilisateur parent = creerUtilisateur(
            RoleUtilisateur.PARENT_TUTEUR,
            etablissement,
            null
        );

        creerResponsabilite(
            etablissement, parent, apprenant
        );

        assertThatThrownBy(() -> creerResponsabilite(
            etablissement, parent, apprenant
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    // METHODES UTILITAIRES

    private Etablissement creerEtablissement() {

        Etablissement e = new Etablissement();

        e.setCodeEtablissement(
            "TEST-" + UUID.randomUUID().toString().substring(0, 12)
        );

        e.setNomEtablissement("Etablissement de test");
        e.setDevise(Devise.USD);

        return etablissementRepository.saveAndFlush(e);
    }

    private Apprenant creerApprenant(Etablissement e) {

        Apprenant a = new Apprenant();

        a.setEtablissement(e);
        a.setMatricule("APP-" + UUID.randomUUID());
        a.setNom("TEST");
        a.setPrenom("Apprenant");

        return apprenantRepository.saveAndFlush(a);
    }

    private Utilisateur creerUtilisateur(
            RoleUtilisateur role,
            Etablissement etablissement,
            Apprenant apprenant) {

        Utilisateur u = new Utilisateur();

        u.setNomComplet("Utilisateur de test");
        u.setEmail(UUID.randomUUID() + "@example.com");
        u.setPasswordHash(
            passwordEncoder.encode(MOT_DE_PASSE_TEST)
        );

        u.setRole(role);
        u.setEtablissement(etablissement);
        u.setApprenant(apprenant);

        return utilisateurRepository.saveAndFlush(u);
    }

    private ResponsableApprenant creerResponsabilite(
            Etablissement etablissement,
            Utilisateur responsable,
            Apprenant apprenant) {

        ResponsableApprenant r = new ResponsableApprenant();

        r.setEtablissement(etablissement);
        r.setResponsable(responsable);
        r.setApprenant(apprenant);
        r.setLienParente(LienParente.TUTEUR_LEGAL);

        return responsableRepository.saveAndFlush(r);
    }
}