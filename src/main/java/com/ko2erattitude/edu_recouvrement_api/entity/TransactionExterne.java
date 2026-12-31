package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.*;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transaction_externe")
public class TransactionExterne {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_transaction_externe")
    private UUID idTransactionExterne;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_compte_encaissement", nullable = false)
    private CompteEncaissement compteEncaissement;

    @Column(name = "transaction_id",
            nullable = false, length = 150)
    private String transactionId;

    @Column(name = "reference_externe", length = 150)
    private String referenceExterne;

    @Column(name = "reference_creance", length = 150)
    private String referenceCreance;

    @Column(name = "reference_apprenant", length = 150)
    private String referenceApprenant;

    @Column(name = "montant_transaction",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal montantTransaction;

    @Column(name = "frais_transaction",
            precision = 19, scale = 2)
    private BigDecimal fraisTransaction;

    @Column(name = "montant_net_regle",
            precision = 19, scale = 2)
    private BigDecimal montantNetRegle;

    @Column(name = "devise", nullable = false, length = 3)
    private String devise;

    @Column(name = "nom_payeur", length = 150)
    private String nomPayeur;

    @Column(name = "telephone_payeur", length = 30)
    private String telephonePayeur;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_transaction",
            nullable = false, length = 25)
    private StatutTransaction statutTransaction;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_rapprochement",
            nullable = false, length = 30)
    private StatutRapprochement statutRapprochement;

    @Column(name = "date_transaction", nullable = false)
    private Instant dateTransaction;

    @Column(name = "date_reception",
            nullable = false, updatable = false)
    private Instant dateReception;

    @Column(name = "date_confirmation")
    private Instant dateConfirmation;

    @Enumerated(EnumType.STRING)
    @Column(name = "origine_reception",
            nullable = false, length = 20, updatable = false)
    private OrigineTransaction origineReception;

    @Enumerated(EnumType.STRING)
    @Column(name = "origine_confirmation", length = 20)
    private OrigineTransaction origineConfirmation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur_reception",
            updatable = false)
    private Utilisateur utilisateurReception;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur_confirmation")
    private Utilisateur utilisateurConfirmation;

    @Column(name = "reference_confirmation", length = 200)
    private String referenceConfirmation;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "politique_commission", length = 20)
    private PolitiqueCommission politiqueCommission;

    @Column(name = "montant_imputable",
            precision = 19, scale = 2)
    private BigDecimal montantImputable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur_politique_commission")
    private Utilisateur utilisateurPolitiqueCommission;

    @Column(name = "date_definition_politique")
    private Instant dateDefinitionPolitique;

    protected TransactionExterne() {
    }

    public TransactionExterne(
            Etablissement etablissement,
            CompteEncaissement compteEncaissement,
            String transactionId,
            String referenceExterne,
            String referenceCreance,
            String referenceApprenant,
            BigDecimal montantTransaction,
            String nomPayeur,
            String telephonePayeur,
            Instant dateTransaction,
            OrigineTransaction origineReception,
            Utilisateur utilisateurReception
    ) {
        this.etablissement = etablissement;
        this.compteEncaissement = compteEncaissement;
        this.transactionId = transactionId;
        this.referenceExterne = referenceExterne;
        this.referenceCreance = referenceCreance;
        this.referenceApprenant = referenceApprenant;
        this.montantTransaction = montantTransaction;
        this.devise = compteEncaissement.getDevise();
        this.nomPayeur = nomPayeur;
        this.telephonePayeur = telephonePayeur;
        this.dateTransaction = dateTransaction;
        this.dateReception = Instant.now();

        this.statutTransaction =
                StatutTransaction.EN_ATTENTE;

        this.statutRapprochement =
                StatutRapprochement.NON_RAPPROCHEE;
        this.origineReception = origineReception;
        this.utilisateurReception = utilisateurReception;
    }

    public UUID getIdTransactionExterne() {
        return idTransactionExterne;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public CompteEncaissement getCompteEncaissement() {
        return compteEncaissement;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getReferenceExterne() {
        return referenceExterne;
    }

    public String getReferenceCreance() {
        return referenceCreance;
    }

    public String getReferenceApprenant() {
        return referenceApprenant;
    }

    public BigDecimal getMontantTransaction() {
        return montantTransaction;
    }

    public BigDecimal getFraisTransaction() {
        return fraisTransaction;
    }

    public BigDecimal getMontantNetRegle() {
        return montantNetRegle;
    }

    public String getDevise() {
        return devise;
    }

    public String getNomPayeur() {
        return nomPayeur;
    }

    public String getTelephonePayeur() {
        return telephonePayeur;
    }

    public StatutTransaction getStatutTransaction() {
        return statutTransaction;
    }

    public StatutRapprochement getStatutRapprochement() {
        return statutRapprochement;
    }

    public Instant getDateTransaction() {
        return dateTransaction;
    }

    public Instant getDateReception() {
        return dateReception;
    }

    public Instant getDateConfirmation() {
        return dateConfirmation;
    }
    public OrigineTransaction getOrigineReception() {
        return origineReception;
    }

    public OrigineTransaction getOrigineConfirmation() {
        return origineConfirmation;
    }

    public Utilisateur getUtilisateurReception() {
        return utilisateurReception;
    }

    public Utilisateur getUtilisateurConfirmation() {
        return utilisateurConfirmation;
    }

    public String getReferenceConfirmation() {
        return referenceConfirmation;
    }
    public void confirmerManuellement(
            Utilisateur utilisateur,
            BigDecimal fraisTransaction,
            BigDecimal montantNetRegle,
            String referenceConfirmation
    ) {

        if (this.statutTransaction
                != StatutTransaction.EN_ATTENTE) {

            throw new IllegalStateException(
                    "Cette transaction n'est plus en attente."
            );
        }

        this.fraisTransaction = fraisTransaction;
        this.montantNetRegle = montantNetRegle;
        this.referenceConfirmation = referenceConfirmation;

        this.utilisateurConfirmation = utilisateur;
        this.origineConfirmation = OrigineTransaction.MANUELLE;

        this.dateConfirmation = Instant.now();
        this.statutTransaction = StatutTransaction.CONFIRMEE;
    }
    public PolitiqueCommission getPolitiqueCommission() {
        return politiqueCommission;
    }

    public BigDecimal getMontantImputable() {
        return montantImputable;
    }

    public Utilisateur getUtilisateurPolitiqueCommission() {
        return utilisateurPolitiqueCommission;
    }

    public Instant getDateDefinitionPolitique() {
        return dateDefinitionPolitique;
    }
    public void definirPolitiqueCommission(
            Utilisateur utilisateur,
            PolitiqueCommission politique
    ) {

        if (statutTransaction != StatutTransaction.CONFIRMEE) {

            throw new IllegalStateException(
                    "La transaction doit être confirmée."
            );
        }

        if (politique == null || utilisateur == null) {

            throw new IllegalArgumentException(
                    "La politique et l'utilisateur sont obligatoires."
            );
        }

        if (this.politiqueCommission != null) {

            if (this.politiqueCommission != politique) {

                throw new IllegalStateException(
                        "La politique de commission a déjà été définie."
                );
            }

            return;
        }

        this.politiqueCommission = politique;

        this.montantImputable =
                politique == PolitiqueCommission.ETABLISSEMENT
                        ? montantTransaction
                        : montantNetRegle;

        this.utilisateurPolitiqueCommission = utilisateur;
        this.dateDefinitionPolitique = Instant.now();
    }
    public void actualiserRapprochement(
            BigDecimal montantImpute
    ) {

        if (montantImputable == null
                || montantImpute == null
                || montantImpute.signum() < 0

                || montantImpute.compareTo(montantImputable) > 0) {

            throw new IllegalStateException(
                    "Montant imputé invalide."
            );
        }

        if (montantImpute.signum() == 0) {

            this.statutRapprochement =
                    StatutRapprochement.NON_RAPPROCHEE;

        } else if (montantImpute.compareTo(montantImputable) == 0) {

            this.statutRapprochement =
                    StatutRapprochement.RAPPROCHEE;

        } else {

            this.statutRapprochement =
                    StatutRapprochement.PARTIELLEMENT_RAPPROCHEE;
        }
    }
}