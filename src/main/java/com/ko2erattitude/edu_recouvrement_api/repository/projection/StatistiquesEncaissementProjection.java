package com.ko2erattitude.edu_recouvrement_api.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface StatistiquesEncaissementProjection {

    LocalDate getDatePeriode();

    String getDevise();

    String getModePaiement();

    long getNombreOperations();

    BigDecimal getMontantBrut();

    BigDecimal getMontantCommissions();

    BigDecimal getMontantNet();
}