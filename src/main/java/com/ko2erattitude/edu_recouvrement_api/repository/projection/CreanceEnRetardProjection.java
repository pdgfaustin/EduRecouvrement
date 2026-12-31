package com.ko2erattitude.edu_recouvrement_api.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface CreanceEnRetardProjection {

    UUID getIdCreance();
    UUID getIdInscription();
    UUID getIdApprenant();

    String getMatricule();
    String getNom();
    String getPostnom();
    String getPrenom();

    UUID getIdPromotion();
    String getLibellePromotion();

    UUID getIdFrais();
    String getLibelleFrais();

    String getPeriode();
    String getDevise();

    BigDecimal getMontantPrevu();
    BigDecimal getMontantPaye();
    BigDecimal getResteAPayer();

    LocalDate getDateEcheance();
    int getJoursRetard();
}