package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.Devise;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
/**
 * 
 * @author Faustin PADINGANYI
 */
@Entity
@Table(
    name = "etablissement",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_etablissement_code",
            columnNames = "code_etablissement"
        ),
        @UniqueConstraint(
            name = "uk_etablissement_email",
            columnNames = "email"
        ),
        @UniqueConstraint(
            name = "uk_etablissement_telephone",
            columnNames = "telephone"
        )
    }
)
public class Etablissement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_etablissement")
    private UUID idEtablissement;

    @NotBlank
    @Size(max = 30)
    @Column(
        name = "code_etablissement",
        nullable = false,
        length = 30
    )
    private String codeEtablissement;

    @NotBlank
    @Size(max = 150)
    @Column(
        name = "nom_etablissement",
        nullable = false,
        length = 150
    )
    private String nomEtablissement;

    @Size(max = 255)
    @Column(name = "adresse", length = 255)
    private String adresse;

    @Size(max = 30)
    @Column(name = "telephone", length = 30)
    private String telephone;

    @Email
    @Size(max = 254)
    @Column(name = "email", length = 254)
    private String email;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "devise", nullable = false, length = 3)
    private Devise devise;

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

    // Getters et setters

    public void setEmail(String email) {
        this.email = email == null || email.isBlank()
            ? null
            : email.strip().toLowerCase(Locale.ROOT);
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone == null || telephone.isBlank()
            ? null
            : telephone.strip();
    }
    public UUID getIdEtablissement() {
        return idEtablissement;
    }

    public String getCodeEtablissement() {
        return codeEtablissement;
    }

    public void setCodeEtablissement(String codeEtablissement) {
        this.codeEtablissement = codeEtablissement == null
            ? null
            : codeEtablissement.strip().toUpperCase(Locale.ROOT);
    }

    public String getNomEtablissement() {
        return nomEtablissement;
    }

    public void setNomEtablissement(String nomEtablissement) {
        this.nomEtablissement = nomEtablissement;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    public Devise getDevise() {
        return devise;
    }

    public void setDevise(Devise devise) {
        this.devise = devise;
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