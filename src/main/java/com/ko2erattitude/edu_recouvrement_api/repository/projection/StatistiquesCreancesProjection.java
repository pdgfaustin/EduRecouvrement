package com.ko2erattitude.edu_recouvrement_api.repository.projection;

import java.math.BigDecimal;

public interface StatistiquesCreancesProjection {

    String getDevise();

    long getNombreCreancesActives();

    long getNombreCreancesAnnulees();

    long getNombreCreancesSoldees();

    long getNombreCreancesEnRetard();

    BigDecimal getMontantPrevu();

    BigDecimal getMontantPaye();

    BigDecimal getResteAPayer();

    BigDecimal getMontantEnRetard();
}