package com.ko2erattitude.edu_recouvrement_api.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "promotion")
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_promotion")
    private UUID idPromotion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_niveau", nullable = false)
    private Niveau niveau;

    @Column(name = "code_promotion",
            nullable = false, length = 50)
    private String codePromotion;

    @Column(name = "libelle_promotion",
            nullable = false, length = 150)
    private String libellePromotion;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    protected Promotion() {
    }

    public Promotion(
            Etablissement etablissement,
            Niveau niveau,
            String codePromotion,
            String libellePromotion
    ) {
        this.etablissement = etablissement;
        this.niveau = niveau;
        this.codePromotion = codePromotion;
        this.libellePromotion = libellePromotion;
        this.actif = true;
    }

    public UUID getIdPromotion() {
        return idPromotion;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public Niveau getNiveau() {
        return niveau;
    }

    public String getCodePromotion() {
        return codePromotion;
    }

    public String getLibellePromotion() {
        return libellePromotion;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}