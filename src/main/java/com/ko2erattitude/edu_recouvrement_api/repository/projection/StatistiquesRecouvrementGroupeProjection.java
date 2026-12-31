package com.ko2erattitude.edu_recouvrement_api.repository.projection;

import java.util.UUID;

public interface StatistiquesRecouvrementGroupeProjection
        extends StatistiquesCreancesProjection {

    UUID getIdGroupe();

    String getCodeGroupe();

    String getLibelleGroupe();
}