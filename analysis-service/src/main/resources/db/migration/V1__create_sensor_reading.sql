CREATE TABLE sensor_reading (
    id              BIGSERIAL PRIMARY KEY,
    machine_id      TEXT NOT NULL,
    ts              TIMESTAMP NOT NULL,
    vibration       DOUBLE PRECISION NOT NULL,
    temperature     DOUBLE PRECISION NOT NULL,
    current         DOUBLE PRECISION NOT NULL,
    pressure        DOUBLE PRECISION NOT NULL,
    received_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_sensor_reading UNIQUE (machine_id, ts)
);