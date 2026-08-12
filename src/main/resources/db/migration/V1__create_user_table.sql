CREATE TABLE users (
    id      BIGINT          GENERATED ALWAYS AS IDENTITY,
    name    VARCHAR(255)    NOT NULL
);