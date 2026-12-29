CREATE TABLE annee_academique (

    id_annee_academique UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    libelle_annee VARCHAR(30) NOT NULL,

    date_debut DATE NOT NULL,

    date_fin DATE NOT NULL,

    statut_annee VARCHAR(20) NOT NULL
        DEFAULT 'EN_PREPARATION',

    CONSTRAINT fk_annee_academique_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement(id_etablissement),

    CONSTRAINT uk_annee_academique_etablissement_libelle
        UNIQUE (id_etablissement, libelle_annee),

    CONSTRAINT uk_annee_academique_etablissement_id
        UNIQUE (id_etablissement, id_annee_academique),

    CONSTRAINT ck_annee_academique_dates
        CHECK (date_fin > date_debut),

    CONSTRAINT ck_annee_academique_statut
        CHECK (
            statut_annee IN (
                'EN_PREPARATION',
                'OUVERTE',
                'CLOTUREE'
            )
        )
);

CREATE UNIQUE INDEX uk_annee_academique_ouverte
ON annee_academique(id_etablissement)
WHERE statut_annee = 'OUVERTE';