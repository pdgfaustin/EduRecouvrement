package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.exception.AuthentificationException;
import com.ko2erattitude.edu_recouvrement_api.repository.UtilisateurRepository;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository repository;
    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.audience}")
    private String audience;

    @Value("${app.jwt.expiration}")
    private long expiration;

    public AuthService(
            AuthenticationManager authenticationManager,
            UtilisateurRepository repository,
            JwtEncoder jwtEncoder) {

        this.authenticationManager = authenticationManager;
        this.repository = repository;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO connecter(LoginRequestDTO dto) {

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (dto.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new AuthentificationException();
        }

        try {

            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken
                            .unauthenticated(email, dto.password())
            );

        } catch (AuthenticationException ex) {
            throw new AuthentificationException();
        }

        var utilisateur = repository.findByEmail(email)
                .orElseThrow(AuthentificationException::new);

        Instant maintenant = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(utilisateur.getIdUtilisateur().toString())
                .issuedAt(maintenant)
                .expiresAt(maintenant.plusSeconds(expiration))
                .id(UUID.randomUUID().toString())
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new LoginResponseDTO(

                token,
                "Bearer",
                expiration,
                utilisateur.getIdUtilisateur(),
                utilisateur.getRole(),

                utilisateur.getEtablissement() == null
                        ? null
                        : utilisateur.getEtablissement()
                                .getIdEtablissement(),

                utilisateur.getApprenant() == null
                        ? null
                        : utilisateur.getApprenant()
                                .getIdApprenant(),

                utilisateur.getNomComplet()
        );
    }
}