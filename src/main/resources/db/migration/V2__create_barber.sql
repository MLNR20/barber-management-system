CREATE TABLE barber (
    id           BIGSERIAL PRIMARY KEY,
    first_name   VARCHAR(100) NOT NULL,
    last_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(254),
    phone_number VARCHAR(20),
    date_joined  DATE NOT NULL
);
