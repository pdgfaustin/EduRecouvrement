package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.StatutCreance;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "creance")
public class Creance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_creance")
    private UUID idCreance;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_inscription", nullable = false)
    private Inscription inscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tarification_frais", nullable = false)
    private TarificationFrais tarificationFrais;

    @Column(name = "periode", nullable = false, length = 30)
    private String periode;

    @Column(name = "montant_prevu",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal montantPrevu;

    @Column(name = "montant_initial_paye",
            nullable = false, precision = 19, scale = 2)
    private BigDecimal montantInitialPaye;

    @Column(name = "devise", nullable = false, length = 3)
    private String devise;

    @Column(name = "date_echeance", nullable = false)
    private LocalDate dateEcheance;

    @Column(name = "date_creation",
            nullable = false, updatable = false)
    private Instant dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_creance",
            nullable = false, length = 20)
    private StatutCreance statutCreance;

    @Column(name = "annulee_par_inscription", nullable = false)
    private boolean annuleeParInscription = false;
    
    protected Creance() {
    }

    public Creance(
            Etablissement etablissement,
            Inscription inscription,
            TarificationFrais tarificationFrais,
            String periode,
            LocalDate dateEcheance
    ) {
        this.etablissement = etablissement;
        this.inscription = inscription;
        this.tarificationFrais = tarificationFrais;
        this.periode = periode;

        this.montantPrevu =
                tarificationFrais.getMontantPrevu();

        this.montantInitialPaye = BigDecimal.ZERO;

        this.devise = tarificationFrais.getDevise();

        this.dateEcheance = dateEcheance;
        this.dateCreation = Instant.now();
        this.statutCreance = StatutCreance.ACTIVE;
    }

    public UUID getIdCreance() {
        return idCreance;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public Inscription getInscription() {
        return inscription;
    }

    public TarificationFrais getTarificationFrais() {
        return tarificationFrais;
    }

    public String getPeriode() {
        return periode;
    }

    public BigDecimal getMontantPrevu() {
        return montantPrevu;
    }

    public BigDecimal getMontantInitialPaye() {
        return montantInitialPaye;
    }

    public String getDevise() {
        return devise;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }
    public boolean isAnnuleeParInscription() {
        return annuleeParInscription;
    }
    public StatutCreance getStatutCreance() {
        return statutCreance;
    }
    public void annulerSuiteInscription() {

        if (statutCreance != StatutCreance.ACTIVE) {

            throw new IllegalStateException(
                    "Seule une créance active peut être annulée."
            );
        }

        this.statutCreance = StatutCreance.ANNULEE;

        this.annuleeParInscription = true;
    }
    public void reactiverSuiteInscription() {

        if (statutCreance != StatutCreance.ANNULEE
                || !annuleeParInscription) {

            throw new IllegalStateException(
                    "Cette créance ne peut pas être réactivée par l'inscription."
            );
        }

        this.statutCreance = StatutCreance.ACTIVE;

        this.annuleeParInscription = false;
    }
}