ALTER TABLE apprenant
ADD CONSTRAINT uk_apprenant_etablissement_telephone
UNIQUE (id_etablissement, telephone_contact);

ALTER TABLE apprenant
ADD CONSTRAINT ck_apprenant_format_telephone
CHECK (
    telephone_contact IS NULL
    OR telephone_contact ~ '^[+][1-9][0-9]{1,14}$'
);