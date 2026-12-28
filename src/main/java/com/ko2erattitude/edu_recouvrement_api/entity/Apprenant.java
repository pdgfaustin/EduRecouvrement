package com.ko2erattitude.edu_recouvrement_api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.Locale;
import java.util.UUID;

@Entity
@Table(
    name = "apprenant",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_apprenant_matricule",
            columnNames = {
                "id_etablissement",
                "matricule"
            }
        )
    }
)
public class Apprenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_apprenant")
    private UUID idApprenant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_etablissement", nullable = false)
    private Etablissement etablissement;

    @NotBlank
    @Size(max = 50)
    @Column(name = "matricule", nullable = false, length = 50)
    private String matricule;

    @NotBlank
    @Size(max = 100)
    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Size(max = 100)
    @Column(name = "postnom", length = 100)
    private String postnom;

    @Size(max = 100)
    @Column(name = "prenom", length = 100)
    private String prenom;

    @Size(max = 30)
    @Column(name = "telephone_contact", length = 30)
    private String telephoneContact;

    @Column(name = "actif", nullable = false)
    private boolean actif = true;

    public UUID getIdApprenant() {
        return idApprenant;
    }

    public Etablissement getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(Etablissement etablissement) {
        this.etablissement = etablissement;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule == null
            ? null
            : matricule.strip().toUpperCase(Locale.ROOT);
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPostnom() {
        return postnom;
    }

    public void setPostnom(String postnom) {
        this.postnom = postnom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephoneContact() {
        return telephoneContact;
    }

    public void setTelephoneContact(String telephoneContact) {
        this.telephoneContact = telephoneContact;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}