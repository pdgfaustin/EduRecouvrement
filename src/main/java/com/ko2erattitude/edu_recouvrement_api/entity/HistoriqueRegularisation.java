package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.TypeEvenementRegularisation;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "historique_regularisation")
public class HistoriqueRegularisation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_historique_regularisation")
    private UUID idHistoriqueRegularisation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_inscription", nullable = false)
    private Inscription inscription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_creance")
    private Creance creance;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_evenement",
            nullable = false, length = 30)
    private TypeEvenementRegularisation typeEvenement;

    @Column(name = "ancien_statut",
            nullable = false, length = 20)
    private String ancienStatut;

    @Column(name = "nouveau_statut",
            nullable = false, length = 20)
    private String nouveauStatut;

    @Column(name = "motif",
            nullable = false, length = 500)
    private String motif;

    @Column(name = "date_evenement",
            nullable = false, updatable = false)
    private Instant dateEvenement;

    protected HistoriqueRegularisation() {
    }

    public HistoriqueRegularisation(
            Etablissement etablissement,
            Inscription inscription,
            Creance creance,
            Utilisateur utilisateur,
            TypeEvenementRegularisation typeEvenement,
            String ancienStatut,
            String nouveauStatut,
            String motif
    ) {
        this.etablissement = etablissement;
        this.inscription = inscription;
        this.creance = creance;
        this.utilisateur = utilisateur;
        this.typeEvenement = typeEvenement;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.motif = motif;
        this.dateEvenement = Instant.now();
    }

    public UUID getIdHistoriqueRegularisation() {
        return idHistoriqueRegularisation;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public Inscription getInscription() {
        return inscription;
    }

    public Creance getCreance() {
        return creance;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public TypeEvenementRegularisation getTypeEvenement() {
        return typeEvenement;
    }

    public String getAncienStatut() {
        return ancienStatut;
    }

    public String getNouveauStatut() {
        return nouveauStatut;
    }

    public String getMotif() {
        return motif;
    }

    public Instant getDateEvenement() {
        return dateEvenement;
    }
}