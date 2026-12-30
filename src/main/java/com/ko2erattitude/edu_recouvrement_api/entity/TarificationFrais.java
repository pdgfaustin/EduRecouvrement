package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.PeriodiciteFrais;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "tarification_frais")
public class TarificationFrais {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_tarification_frais")
    private UUID idTarificationFrais;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_frais", nullable = false)
    private Frais frais;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_annee_academique", nullable = false)
    private AnneeAcademique anneeAcademique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_niveau", nullable = false)
    private Niveau niveau;

    @Column(name = "montant_prevu",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal montantPrevu;

    @Column(name = "devise", nullable = false, length = 3)
    private String devise;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodicite",
            nullable = false, length = 20)
    private PeriodiciteFrais periodicite;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    protected TarificationFrais() {
    }

    public TarificationFrais(
            Etablissement etablissement,
            Frais frais,
            AnneeAcademique anneeAcademique,
            Niveau niveau,
            BigDecimal montantPrevu,
            String devise,
            PeriodiciteFrais periodicite
    ) {
        this.etablissement = etablissement;
        this.frais = frais;
        this.anneeAcademique = anneeAcademique;
        this.niveau = niveau;
        this.montantPrevu = montantPrevu;
        this.devise = devise;
        this.periodicite = periodicite;
        this.actif = true;
    }

    public UUID getIdTarificationFrais() {
        return idTarificationFrais;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public Frais getFrais() {
        return frais;
    }

    public AnneeAcademique getAnneeAcademique() {
        return anneeAcademique;
    }

    public Niveau getNiveau() {
        return niveau;
    }

    public BigDecimal getMontantPrevu() {
        return montantPrevu;
    }

    public String getDevise() {
        return devise;
    }

    public PeriodiciteFrais getPeriodicite() {
        return periodicite;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}