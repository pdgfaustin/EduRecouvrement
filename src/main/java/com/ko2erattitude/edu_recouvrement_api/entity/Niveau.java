package com.ko2erattitude.edu_recouvrement_api.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "niveau")
public class Niveau {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_niveau")
    private UUID idNiveau;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @Column(name = "code_niveau", nullable = false, length = 30)
    private String codeNiveau;

    @Column(name = "libelle_niveau", nullable = false, length = 120)
    private String libelleNiveau;

    @Column(name = "ordre_niveau", nullable = false)
    private Integer ordreNiveau;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    protected Niveau() {
    }

    public Niveau(
            Etablissement etablissement,
            String codeNiveau,
            String libelleNiveau,
            Integer ordreNiveau
    ) {
        this.etablissement = etablissement;
        this.codeNiveau = codeNiveau;
        this.libelleNiveau = libelleNiveau;
        this.ordreNiveau = ordreNiveau;
        this.actif = true;
    }

    public UUID getIdNiveau() {
        return idNiveau;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public String getCodeNiveau() {
        return codeNiveau;
    }

    public String getLibelleNiveau() {
        return libelleNiveau;
    }

    public Integer getOrdreNiveau() {
        return ordreNiveau;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}