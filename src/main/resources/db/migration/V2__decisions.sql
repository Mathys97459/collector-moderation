-- Journal des décisions du contrôle automatique : traçabilité et rejeu idempotent.
CREATE TABLE decision (
    article_id  UUID         PRIMARY KEY,
    vendeur_id  VARCHAR(64)  NOT NULL,
    publie      BOOLEAN      NOT NULL,
    motifs      VARCHAR(2000),
    decide_le   TIMESTAMP WITH TIME ZONE NOT NULL
);
