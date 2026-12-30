package com.ko2erattitude.edu_recouvrement_api.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "frais")
public class Frais {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_frais")
    private UUID idFrais;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @Column(name = "code_frais", nullable = false, length = 50)
    private String codeFrais;

    @Column(name = "libelle_frais",
            nullable = false, length = 150)
    private String libelleFrais;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    protected Frais() {
    }

    public Frais(
            Etablissement etablissement,
            String codeFrais,
            String libelleFrais,
            String description
    ) {
        this.etablissement = etablissement;
        this.codeFrais = codeFrais;
        this.libelleFrais = libelleFrais;
        this.description = description;
        this.actif = true;
    }

    public UUID getIdFrais() {
        return idFrais;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public String getCodeFrais() {
        return codeFrais;
    }

    public String getLibelleFrais() {
        return libelleFrais;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}