package com.ko2erattitude.edu_recouvrement_api.security;

import com.ko2erattitude.edu_recouvrement_api.repository.UtilisateurRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository repository;

    public UtilisateurDetailsService(UtilisateurRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {

        var utilisateur = repository
                .findByEmail(email.strip().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Identifiants invalides."
                        ));

        boolean enabled = utilisateur.isActif()
                && (utilisateur.getEtablissement() == null
                    || utilisateur.getEtablissement().isActif())
                && (utilisateur.getApprenant() == null
                    || utilisateur.getApprenant().isActif());

        return User.withUsername(utilisateur.getEmail())
                .password(utilisateur.getPasswordHash())
                .authorities("ROLE_" + utilisateur.getRole().name())
                .disabled(!enabled)
                .build();
    }
}