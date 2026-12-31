package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.*;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "paiement")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_paiement")
    private UUID idPaiement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_creance", nullable = false)
    private Creance creance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur")
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_transaction_externe")
    private TransactionExterne transactionExterne;

    @Column(name = "reference_paiement",
            nullable = false, length = 100, updatable = false)
    private String referencePaiement;

    @Column(name = "cle_idempotence",
            nullable = false, length = 150, updatable = false)
    private String cleIdempotence;

    @Column(name = "montant_paye",
            nullable = false, precision = 19, scale = 2,
            updatable = false)
    private BigDecimal montantPaye;

    @Column(name = "devise",
            nullable = false, length = 3, updatable = false)
    private String devise;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement",
            nullable = false, length = 20)
    private ModePaiement modePaiement;

    @Enumerated(EnumType.STRING)
    @Column(name = "origine_paiement",
            nullable = false, length = 20)
    private OriginePaiement originePaiement;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_paiement",
            nullable = false, length = 20)
    private StatutPaiement statutPaiement;

    @Column(name = "date_paiement", nullable = false)
    private Instant datePaiement;

    @Column(name = "date_enregistrement",
            nullable = false, updatable = false)
    private Instant dateEnregistrement;

    @Column(name = "date_annulation")
    private Instant dateAnnulation;

    @Column(name = "motif_annulation", length = 500)
    private String motifAnnulation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur_annulation")
    private Utilisateur utilisateurAnnulation;

    protected Paiement() {
    }

    public Paiement(
            Etablissement etablissement,
            Creance creance,
            Utilisateur utilisateur,
            TransactionExterne transactionExterne,
            String referencePaiement,
            String cleIdempotence,
            BigDecimal montantPaye,
            ModePaiement modePaiement,
            OriginePaiement originePaiement,
            Instant datePaiement
    ) {
        this.etablissement = etablissement;
        this.creance = creance;
        this.utilisateur = utilisateur;
        this.transactionExterne = transactionExterne;
        this.referencePaiement = referencePaiement;
        this.cleIdempotence = cleIdempotence;
        this.montantPaye = montantPaye;
        this.devise = creance.getDevise();
        this.modePaiement = modePaiement;
        this.originePaiement = originePaiement;
        this.datePaiement = datePaiement;
        this.dateEnregistrement = Instant.now();
        this.statutPaiement = StatutPaiement.VALIDE;
    }

    public UUID getIdPaiement() {
        return idPaiement;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public Creance getCreance() {
        return creance;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public TransactionExterne getTransactionExterne() {
        return transactionExterne;
    }

    public String getReferencePaiement() {
        return referencePaiement;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }

    public BigDecimal getMontantPaye() {
        return montantPaye;
    }

    public String getDevise() {
        return devise;
    }

    public ModePaiement getModePaiement() {
        return modePaiement;
    }

    public OriginePaiement getOriginePaiement() {
        return originePaiement;
    }

    public StatutPaiement getStatutPaiement() {
        return statutPaiement;
    }

    public Instant getDatePaiement() {
        return datePaiement;
    }

    public Instant getDateEnregistrement() {
        return dateEnregistrement;
    }

    public Instant getDateAnnulation() {
        return dateAnnulation;
    }

    public String getMotifAnnulation() {
        return motifAnnulation;
    }

    public Utilisateur getUtilisateurAnnulation() {
        return utilisateurAnnulation;
    }

    public void annuler(
            Utilisateur utilisateur,
            String motif
    ) {
        this.statutPaiement = StatutPaiement.ANNULE;
        this.utilisateurAnnulation = utilisateur;
        this.motifAnnulation = motif;
        this.dateAnnulation = Instant.now();
    }
}