-- 1. CITTA
CREATE TABLE IF NOT EXISTS citta (
    nome VARCHAR(255) PRIMARY KEY
);

-- 2. UTENTE
CREATE TABLE IF NOT EXISTS utente (
    id VARCHAR(255) PRIMARY KEY,
    tipo BOOLEAN NOT NULL,
    nome VARCHAR(255),
    cognome VARCHAR(255),
    mail VARCHAR(255),
    hash VARCHAR(255)
);

-- 3. MODELLO
CREATE TABLE IF NOT EXISTS modello (
    nome VARCHAR(255) PRIMARY KEY,
    num_passeggeri INTEGER,
    capacita_stiva DOUBLE PRECISION,
    consumo DOUBLE PRECISION,
    autonomia DOUBLE PRECISION,
    valore DOUBLE PRECISION,
    velocita DOUBLE PRECISION DEFAULT 750.0
);

-- 4. AEROPORTI
CREATE TABLE IF NOT EXISTS aeroporti (
    codiceiata VARCHAR(3) PRIMARY KEY,
    nome VARCHAR(255),
    latitudine DOUBLE PRECISION,
    longitudine DOUBLE PRECISION,
    citta VARCHAR(255) REFERENCES citta(nome)
);

-- 5. JETS
CREATE TABLE IF NOT EXISTS jets (
    id VARCHAR(255) PRIMARY KEY,
    id_proprietario VARCHAR(255) REFERENCES utente(id),
    modello_nome VARCHAR(255) REFERENCES modello(nome),
    aeroporto_base VARCHAR(3) REFERENCES aeroporti(codiceiata),
    paga_pilota DOUBLE PRECISION,
    status VARCHAR(50) DEFAULT 'AVAILABLE'
);

-- 6. VOLI
CREATE TABLE IF NOT EXISTS voli (
    id VARCHAR(255) PRIMARY KEY,
    iata_partenza VARCHAR(3) REFERENCES aeroporti(codiceiata),
    iata_arrivo VARCHAR(3) REFERENCES aeroporti(codiceiata),
    jet_id VARCHAR(255) REFERENCES jets(id),
    user_id VARCHAR(255) REFERENCES utente(id),
    data TIMESTAMP,
    durata DOUBLE PRECISION,
    costo DOUBLE PRECISION,
    posti INTEGER
);
