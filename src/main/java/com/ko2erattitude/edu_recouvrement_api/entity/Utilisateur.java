package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.RoleUtilisateur;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "utilisateur",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_utilisateur_email",
            columnNames = "email"
        ),
        @UniqueConstraint(
            name = "uk_utilisateur_apprenant",
            columnNames = "id_apprenant"
        )
    }
)
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_utilisateur")
    private UUID idUtilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etablissement")
    private Etablissement etablissement;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_apprenant")
    private Apprenant apprenant;

    @NotBlank
    @Size(max = 150)
    @Column(
        name = "nom_complet",
        nullable = false,
        length = 150
    )
    private String nomComplet;

    @NotBlank
    @Email
    @Size(max = 254)
    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @NotBlank
    @Size(max = 255)
    @Column(
        name = "password_hash",
        nullable = false,
        length = 255
    )
    private String passwordHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private RoleUtilisateur role;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    @Column(
        name = "date_creation",
        nullable = false,
        updatable = false
    )
    private Instant dateCreation;

    @PrePersist
    protected void onCreate() {
        if (dateCreation == null) {
            dateCreation = Instant.now();
        }
    }

    public UUID getIdUtilisateur() {
        return idUtilisateur;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public Apprenant getApprenant() {
        return apprenant;
    }

    public void setApprenant(Apprenant apprenant) {
        this.apprenant = apprenant;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null
            ? null
            : email.strip().toLowerCase(Locale.ROOT);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    public void setRole(RoleUtilisateur role) {
        this.role = role;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }
}