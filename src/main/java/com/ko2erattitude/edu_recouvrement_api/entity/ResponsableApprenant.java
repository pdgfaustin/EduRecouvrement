package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.LienParente;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "responsable_apprenant",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_responsable_apprenant",
            columnNames = {
                "id_etablissement",
                "id_utilisateur",
                "id_apprenant"
            }
        )
    }
)
public class ResponsableApprenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_responsable_apprenant")
    private UUID idResponsableApprenant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur responsable;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_apprenant", nullable = false)
    private Apprenant apprenant;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(
        name = "lien_parente",
        nullable = false,
        length = 30
    )
    private LienParente lienParente;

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

    public UUID getIdResponsableApprenant() {
        return idResponsableApprenant;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public Utilisateur getResponsable() {
        return responsable;
    }

    public void setResponsable(Utilisateur responsable) {
        this.responsable = responsable;
    }

    public Apprenant getApprenant() {
        return apprenant;
    }

    public void setApprenant(Apprenant apprenant) {
        this.apprenant = apprenant;
    }

    public LienParente getLienParente() {
        return lienParente;
    }

    public void setLienParente(LienParente lienParente) {
        this.lienParente = lienParente;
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