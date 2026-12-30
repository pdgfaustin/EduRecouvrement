package com.ko2erattitude.edu_recouvrement_api.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutInscription;

@Entity
@Table(name = "inscription")
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_inscription")
    private UUID idInscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_apprenant", nullable = false)
    private Apprenant apprenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_annee_academique", nullable = false)
    private AnneeAcademique anneeAcademique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_promotion", nullable = false)
    private Promotion promotion;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_inscription",
            nullable = false, length = 20)
    private StatutInscription statutInscription;

    protected Inscription() {
    }

    public Inscription(
            Etablissement etablissement,
            Apprenant apprenant,
            AnneeAcademique anneeAcademique,
            Promotion promotion,
            LocalDate dateInscription
    ) {
        this.etablissement = etablissement;
        this.apprenant = apprenant;
        this.anneeAcademique = anneeAcademique;
        this.promotion = promotion;
        this.dateInscription = dateInscription;
        this.statutInscription = StatutInscription.ACTIVE;
    }

    public UUID getIdInscription() {
        return idInscription;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public Apprenant getApprenant() {
        return apprenant;
    }

    public AnneeAcademique getAnneeAcademique() {
        return anneeAcademique;
    }

    public Promotion getPromotion() {
        return promotion;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public StatutInscription getStatutInscription() {
        return statutInscription;
    }

    public void setStatutInscription(
            StatutInscription statutInscription
    ) {
        this.statutInscription = statutInscription;
    }
}