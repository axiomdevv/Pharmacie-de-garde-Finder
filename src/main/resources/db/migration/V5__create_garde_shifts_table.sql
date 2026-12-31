CREATE TABLE garde_shifts
(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    import_id BIGINT NOT NULL REFERENCES garde_imports(id) ON DELETE CASCADE,
    pharmacy_id BIGINT NOT NULL REFERENCES pharmacies(id),
    starts_at TIMESTAMPTZ NOT NULL ,
    ends_at TIMESTAMPTZ NOT NULL ,
    CHECK ( ends_at > starts_at ),
    UNIQUE (import_id , pharmacy_id , starts_at)
);