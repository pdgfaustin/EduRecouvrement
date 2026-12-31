package com.ko2erattitude.edu_recouvrement_api.config;

import com.ko2erattitude.edu_recouvrement_api.security.JwtUtilisateurConverter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtUtilisateurConverter converter) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/actuator/health","/api/auth/login")
                    .permitAll()

                .requestMatchers(
                    "/api/etablissements",
                    "/api/etablissements/**"
                )
                    .hasRole("ADMIN_PLATEFORME")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/utilisateurs"
                    ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/mon-etablissement/utilisateurs"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                        "/api/mon-etablissement/responsables-apprenants",
                        "/api/mon-etablissement/responsables-apprenants/**"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/mon-etablissement/apprenants"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/mon-etablissement/apprenants"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/mon-etablissement/utilisateurs/*/statut"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                        "/api/mon-etablissement/annees-academiques",
                        "/api/mon-etablissement/annees-academiques/**"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/niveaux"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/niveaux"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/niveaux/*/etat"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/promotions"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/promotions"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/promotions/*/etat"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/inscriptions"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/inscriptions",
                    "/api/mon-etablissement/inscriptions/apprenants/*"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/inscriptions/*/statut"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/frais"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/frais"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/frais/*/etat"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/tarifications-frais"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/tarifications-frais"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/tarifications-frais/*/etat"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/creances/generer/ANNUELLE",
                    "/api/mon-etablissement/creances/generer/SEMESTRIELLE",
                    "/api/mon-etablissement/creances/generer/TRIMESTRIELLE",
                    "/api/mon-etablissement/creances/generer/MENSUELLE"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/creances/inscriptions/*",
                    "/api/mon-etablissement/creances/annees-academiques/*"
                ).hasAnyRole("ADMIN_ETABLISSEMENT",
                        "AGENT_FINANCIER")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/paiements/comptant"
                ).hasAnyRole("ADMIN_ETABLISSEMENT", "AGENT_FINANCIER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/paiements/creances/*"
                ).hasAnyRole("ADMIN_ETABLISSEMENT", "AGENT_FINANCIER")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/comptes-encaissement"
                ).hasRole("ADMIN_ETABLISSEMENT")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/comptes-encaissement"
                ).hasAnyRole("ADMIN_ETABLISSEMENT", "AGENT_FINANCIER")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/comptes-encaissement/*/etat"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/transactions-externes"
                ).hasAnyRole("ADMIN_ETABLISSEMENT", "AGENT_FINANCIER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/transactions-externes",
                    "/api/mon-etablissement/transactions-externes/*"
                ).hasAnyRole("ADMIN_ETABLISSEMENT", "AGENT_FINANCIER")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/transactions-externes/*/confirmer"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/mon-etablissement/paiements/rapprochement"
                ).hasAnyRole("ADMIN_ETABLISSEMENT", "AGENT_FINANCIER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/paiements/transactions/*"
                ).hasAnyRole("ADMIN_ETABLISSEMENT", "AGENT_FINANCIER")
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/mon-etablissement/paiements/*/annuler"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/inscriptions/*/regularisations"
                ).hasRole("ADMIN_ETABLISSEMENT")
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/situations-financieres/inscriptions/*"
                ).hasAnyRole(
                    "ADMIN_ETABLISSEMENT",
                    "AGENT_FINANCIER"
                )
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/situations-financieres/apprenants/*"
                ).hasAnyRole(
                    "ADMIN_ETABLISSEMENT",
                    "AGENT_FINANCIER"
                )
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/tableau-de-bord/annees-academiques/*"
                ).hasAnyRole(
                    "ADMIN_ETABLISSEMENT",
                    "AGENT_FINANCIER"
                )
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/tableau-de-bord/annees-academiques/*/analyses/*"
                ).hasAnyRole(
                    "ADMIN_ETABLISSEMENT",
                    "AGENT_FINANCIER"
                )
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/tableau-de-bord/annees-academiques/*/creances-en-retard"
                ).hasAnyRole(
                    "ADMIN_ETABLISSEMENT",
                    "AGENT_FINANCIER"
                )
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/mon-etablissement/tableau-de-bord/encaissements"
                ).hasAnyRole(
                    "ADMIN_ETABLISSEMENT",
                    "AGENT_FINANCIER"
                )
                .anyRequest()
                .denyAll()
            )

            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(
                        converter::convertir
                    )
                )
            );

        return http.build();
    }
    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }
}