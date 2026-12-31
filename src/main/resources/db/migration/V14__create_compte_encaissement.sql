CREATE TABLE compte_encaissement (
    id_compte_encaissement UUID PRIMARY KEY,

    id_etablissement UUID NOT NULL,

    type_compte VARCHAR(20) NOT NULL,

    nom_prestataire VARCHAR(100) NOT NULL,

    intitule_compte VARCHAR(150) NOT NULL,

    reference_compte VARCHAR(100) NOT NULL,

    code_marchand VARCHAR(100),

    devise VARCHAR(3) NOT NULL,

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_compte_encaissement_etablissement
        FOREIGN KEY (id_etablissement)
        REFERENCES etablissement (id_etablissement),

    CONSTRAINT uk_compte_encaissement_reference
        UNIQUE (
            id_etablissement,
            type_compte,
            nom_prestataire,
            reference_compte,
            devise
        ),

    CONSTRAINT uk_compte_encaissement_id
        UNIQUE (
            id_etablissement,
            id_compte_encaissement
        ),

    CONSTRAINT uk_compte_encaissement_devise
        UNIQUE (
            id_etablissement,
            id_compte_encaissement,
            devise
        ),

    CONSTRAINT chk_compte_encaissement_type
        CHECK (type_compte IN ('BANQUE', 'MOBILE_MONEY')),

    CONSTRAINT chk_compte_encaissement_devise
        CHECK (devise IN ('USD', 'CDF'))
);