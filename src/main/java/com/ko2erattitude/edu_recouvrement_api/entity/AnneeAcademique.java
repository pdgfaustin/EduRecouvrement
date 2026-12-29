package com.ko2erattitude.edu_recouvrement_api.entity;


import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutAnnee;

@Entity
@Table(name = "annee_academique")
public class AnneeAcademique {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_annee_academique")
    private UUID idAnneeAcademique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @Column(name = "libelle_annee", nullable = false, length = 30)
    private String libelleAnnee;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_annee", nullable = false, length = 20)
    private StatutAnnee statutAnnee = StatutAnnee.EN_PREPARATION;

    public AnneeAcademique() {
    }

    public UUID getIdAnneeAcademique() {
        return idAnneeAcademique;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public String getLibelleAnnee() {
        return libelleAnnee;
    }

    public void setLibelleAnnee(String libelleAnnee) {
        this.libelleAnnee = libelleAnnee;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutAnnee getStatutAnnee() {
        return statutAnnee;
    }

    public void setStatutAnnee(StatutAnnee statutAnnee) {
        this.statutAnnee = statutAnnee;
    }
}