CREATE TABLE garde_imports
(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    city_id BIGINT NOT NULL REFERENCES cities (id),
    source VARCHAR(100) NOT NULL,
    covers_from TIMESTAMPTZ NOT NULL,
    covers_to TIMESTAMPTZ NOT NULL ,
    status VARCHAR(15) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ,
    CHECK (covers_to > covers_from),
    CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED'))
);

