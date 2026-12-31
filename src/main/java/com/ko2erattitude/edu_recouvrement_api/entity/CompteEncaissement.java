package com.ko2erattitude.edu_recouvrement_api.entity;

import com.ko2erattitude.edu_recouvrement_api.enums.TypeCompteEncaissement;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "compte_encaissement")
public class CompteEncaissement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_compte_encaissement")
    private UUID idCompteEncaissement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_compte", nullable = false, length = 20)
    private TypeCompteEncaissement typeCompte;

    @Column(name = "nom_prestataire", nullable = false, length = 100)
    private String nomPrestataire;

    @Column(name = "intitule_compte", nullable = false, length = 150)
    private String intituleCompte;

    @Column(name = "reference_compte", nullable = false, length = 100)
    private String referenceCompte;

    @Column(name = "code_marchand", length = 100)
    private String codeMarchand;

    @Column(name = "devise", nullable = false, length = 3)
    private String devise;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    protected CompteEncaissement() {
    }

    public CompteEncaissement(
            Etablissement etablissement,
            TypeCompteEncaissement typeCompte,
            String nomPrestataire,
            String intituleCompte,
            String referenceCompte,
            String codeMarchand,
            String devise
    ) {
        this.etablissement = etablissement;
        this.typeCompte = typeCompte;
        this.nomPrestataire = nomPrestataire;
        this.intituleCompte = intituleCompte;
        this.referenceCompte = referenceCompte;
        this.codeMarchand = codeMarchand;
        this.devise = devise;
        this.actif = true;
    }

    public UUID getIdCompteEncaissement() {
        return idCompteEncaissement;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public TypeCompteEncaissement getTypeCompte() {
        return typeCompte;
    }

    public String getNomPrestataire() {
        return nomPrestataire;
    }

    public String getIntituleCompte() {
        return intituleCompte;
    }

    public String getReferenceCompte() {
        return referenceCompte;
    }

    public String getCodeMarchand() {
        return codeMarchand;
    }

    public String getDevise() {
        return devise;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}