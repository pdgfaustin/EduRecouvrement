UPDATE etablissement
SET email = NULLIF(LOWER(TRIM(email)), ''),
    telephone = NULLIF(TRIM(telephone), '');

ALTER TABLE etablissement
    ADD CONSTRAINT uk_etablissement_email
        UNIQUE (email),
    ADD CONSTRAINT uk_etablissement_telephone
        UNIQUE (telephone),
    ADD CONSTRAINT ck_etablissement_email_normalise
        CHECK (email = LOWER(TRIM(email)) AND email <> ''),
    ADD CONSTRAINT ck_etablissement_telephone_format
        CHECK (telephone ~ '^[+][1-9][0-9]{7,14}$');