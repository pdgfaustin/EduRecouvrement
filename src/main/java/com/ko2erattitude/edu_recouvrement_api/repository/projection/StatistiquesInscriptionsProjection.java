package com.ko2erattitude.edu_recouvrement_api.repository.projection;

public interface StatistiquesInscriptionsProjection {

    long getNombreInscriptions();

    long getNombreInscriptionsActives();

    long getNombreInscriptionsTerminees();

    long getNombreInscriptionsAnnulees();
}