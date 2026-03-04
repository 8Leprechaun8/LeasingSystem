--liquibase formatted sql

--changeset dvoyevodin_10022026:1
--preconditions onFail:HALT onError:HALT
CREATE TABLE IF NOT EXISTS cars (
    vin VARCHAR(17) PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    year INTEGER NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    status VARCHAR(100) NOT NULL
);

--changeset dvoyevodin_10022026:2
--preconditions onFail:HALT onError:HALT
CREATE TABLE IF NOT EXISTS clients (
    id SERIAL PRIMARY KEY,
    fio VARCHAR(100) NOT NULL,
    passport VARCHAR(11) NOT NULL,
    phone VARCHAR(12) NOT NULL
);

--changeset dvoyevodin_10022026:3
--preconditions onFail:HALT onError:HALT
CREATE TABLE IF NOT EXISTS contracts(
    number SERIAL PRIMARY KEY,
    car_vin VARCHAR(17) NOT NULL,
    client_id INTEGER NOT NULL,
    down_payment DECIMAL(10,2) NOT NULL,
    period_in_months INTEGER NOT NULL,
    sum DECIMAL(10,2) NOT NULL,
    status VARCHAR(100) NOT NULL,
    rate DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (car_vin) REFERENCES cars (vin),
    FOREIGN KEY (client_id) REFERENCES clients (id)
);

--changeset dvoyevodin_10022026:4
--preconditions onFail:HALT onError:HALT
CREATE TABLE IF NOT EXISTS payments (
    number INTEGER NOT NULL,
    sum DECIMAL(10,2) NOT NULL,
    status VARCHAR(100) NOT NULL,
    number_of_contract INTEGER NOT NULL,
    PRIMARY KEY (number, number_of_contract),
    FOREIGN KEY (number_of_contract) REFERENCES contracts (number)
);

--changeset dvoyevodin_17022026:1
--preconditions onFail:HALT onError:HALT
CREATE TABLE IF NOT EXISTS users (
    id uuid PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    is_active BOOLEAN NOT NULL
);

--changeset dvoyevodin_17022026:2
--preconditions onFail:HALT onError:HALT
CREATE TABLE IF NOT EXISTS roles (
    user_id uuid NOT NULL,
    title VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id, title),
    FOREIGN KEY (user_id) REFERENCES users (id)

);

--changeset dvoyevodin_17022026:3
--preconditions onFail:HALT onError:HALT
INSERT INTO users (id, username, password, is_active)
VALUES ('bda4b32d-7e09-4dd5-8dd4-afe3260d358b', 'mokrushin',
'$2a$10$RJ9Zpo0wUToyyTHNBM3uaukfSzto7JUc3eL6mCfu.un1hbpQpbZQ2', true);

--changeset dvoyevodin_17022026:4
--preconditions onFail:HALT onError:HALT
INSERT INTO users (id, username, password, is_active)
VALUES ('57894ae8-7ddf-426c-a161-3b5470d94d7c', 'snegirev',
'$2a$10$RJ9Zpo0wUToyyTHNBM3uaukfSzto7JUc3eL6mCfu.un1hbpQpbZQ2', true);

--changeset dvoyevodin_17022026:5
--preconditions onFail:HALT onError:HALT
INSERT INTO roles (user_id, title)
VALUES ('bda4b32d-7e09-4dd5-8dd4-afe3260d358b', 'ROLE_ADMIN');

--changeset dvoyevodin_17022026:6
--preconditions onFail:HALT onError:HALT
INSERT INTO roles (user_id, title)
VALUES ('bda4b32d-7e09-4dd5-8dd4-afe3260d358b', 'ROLE_USER');

--changeset dvoyevodin_17022026:7
--preconditions onFail:HALT onError:HALT
INSERT INTO roles (user_id, title)
VALUES ('57894ae8-7ddf-426c-a161-3b5470d94d7c', 'ROLE_USER');
