package com.ko2erattitude.edu_recouvrement_api.config;

import com.ko2erattitude.edu_recouvrement_api.entity.Utilisateur;
import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;
import com.ko2erattitude.edu_recouvrement_api.repository.UtilisateurRepository;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.*;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("bootstrap-admin")
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AdminBootstrap.class);

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public AdminBootstrap(
            UtilisateurRepository repository,
            PasswordEncoder passwordEncoder,
            Environment environment) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (repository.existsByRole(RoleUtilisateur.ADMIN_PLATEFORME)) {

            log.info("Un administrateur plateforme existe déjà.");
            return;
        }

        String email = environment
                .getRequiredProperty("EDU_ADMIN_EMAIL")
                .strip()
                .toLowerCase(Locale.ROOT);

        String password = environment
                .getRequiredProperty("EDU_ADMIN_PASSWORD");

        if (password.length() < 14
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Mot de passe administrateur non conforme."
            );
        }

        if (repository.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Cette adresse mail est déjà utilisée."
            );
        }

        Utilisateur admin = new Utilisateur();

        admin.setNomComplet("Administrateur Ko2er-Attitude SA");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(RoleUtilisateur.ADMIN_PLATEFORME);
        admin.setActif(true);

        repository.saveAndFlush(admin);

        log.info("Administrateur plateforme créé avec succès.");
    }
}