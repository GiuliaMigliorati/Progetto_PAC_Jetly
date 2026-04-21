-- 1. CITTA
INSERT INTO citta (nome) VALUES 
('Roma'),
('Milano'),
('Parigi'),
('Londra'),
('Berlino'),
('Madrid'),
('New York'),
('Zurigo');

-- 2. UTENTI
INSERT INTO utente (id, tipo, nome, cognome, mail, hash) VALUES 
('USR001', true,  'Mario', 'Rossi', 'mario.rossi@email.com', 'password'),
('USR002', true,  'Luca', 'Bianchi', 'luca.bianchi@email.com', 'password'),
('USR003', true,  'Elena', 'Verdi', 'elena.verdi@email.com', 'password'),
('USR004', true,  'Giovanni', 'Neri', 'giovanni.neri@email.com', 'password'),
('proprietario', true, 'Marco', 'Valeri', 'marco.valeri@email.com', 'proprietario'),
('cliente', false, 'Alessandro', 'Gentili', 'alessandro.gentili@email.com', 'cliente'),
('cliente2', false, 'Sofia', 'Neri', 'sofia.neri@email.com', 'password'),
('cliente3', false, 'Davide', 'Bruni', 'davide.bruni@email.com', 'password'),
('cliente4', false, 'Martina', 'Galli', 'martina.galli@email.com', 'password');

-- 3. MODELLI (Consumo L/100km, Velocità Km/h)
INSERT INTO modello (nome, num_passeggeri, capacita_stiva, consumo, autonomia, valore, velocita) VALUES 
('Gulfstream G650', 16, 5.0, 180.0, 13000.0, 65000000.0, 950.0),
('Cessna Citation Latitude', 9, 3.5, 120.0, 5000.0, 18000000.0, 820.0),
('Bombardier Global 7500', 19, 6.0, 200.0, 14000.0, 75000000.0, 980.0),
('Embraer Phenom 300', 8, 2.5, 90.0, 3600.0, 9500000.0, 780.0),
('Pilatus PC-24', 6, 2.0, 85.0, 3700.0, 10700000.0, 720.0),
('HondaJet', 5, 1.8, 80.0, 2600.0, 5000000.0, 785.0);

-- 4. AEROPORTI
INSERT INTO aeroporti (codiceiata, nome, latitudine, longitudine, citta) VALUES 
('FCO', 'Leonardo da Vinci', 41.8003, 12.2389, 'Roma'),
('LIN', 'Linate', 45.4451, 9.2767, 'Milano'),
('CDG', 'Charles de Gaulle', 49.0097, 2.5479, 'Parigi'),
('LHR', 'London Heathrow', 51.4700, -0.4543, 'Londra'),
('BER', 'Berlin Brandenburg', 52.3667, 13.5033, 'Berlino'),
('MAD', 'Madrid Barajas', 40.4839, -3.5680, 'Madrid'),
('JFK', 'John F. Kennedy', 40.6413, -73.7781, 'New York'),
('ZRH', 'Zurich Airport', 47.4582, 8.5555, 'Zurigo');

-- 5. JETS (Paga Pilota Oraria)
INSERT INTO jets (id, id_proprietario, modello_nome, aeroporto_base, paga_pilota, status) VALUES 
-- Proprietario (3)
('JET001', 'proprietario', 'Gulfstream G650', 'FCO', 150.0, 'AVAILABLE'),
('JET002', 'proprietario', 'Cessna Citation Latitude', 'LIN', 100.0, 'AVAILABLE'),
('JET003', 'proprietario', 'HondaJet', 'FCO', 80.0, 'AVAILABLE'),
-- USR001 (5)
('JET004', 'USR001', 'Bombardier Global 7500', 'CDG', 160.0, 'AVAILABLE'),
('JET005', 'USR001', 'Embraer Phenom 300', 'LHR', 90.0, 'AVAILABLE'),
('JET006', 'USR001', 'Pilatus PC-24', 'MAD', 85.0, 'AVAILABLE'),
('JET007', 'USR001', 'Gulfstream G650', 'JFK', 155.0, 'AVAILABLE'),
('JET008', 'USR001', 'HondaJet', 'LIN', 80.0, 'AVAILABLE'),
-- USR002 (5)
('JET009', 'USR002', 'Cessna Citation Latitude', 'ZRH', 105.0, 'AVAILABLE'),
('JET010', 'USR002', 'Bombardier Global 7500', 'BER', 165.0, 'AVAILABLE'),
('JET011', 'USR002', 'Embraer Phenom 300', 'CDG', 95.0, 'AVAILABLE'),
('JET012', 'USR002', 'Pilatus PC-24', 'LHR', 88.0, 'AVAILABLE'),
('JET013', 'USR002', 'Gulfstream G650', 'FCO', 150.0, 'AVAILABLE'),
-- USR003 (5)
('JET014', 'USR003', 'HondaJet', 'MAD', 82.0, 'AVAILABLE'),
('JET015', 'USR003', 'Cessna Citation Latitude', 'LIN', 100.0, 'AVAILABLE'),
('JET016', 'USR003', 'Bombardier Global 7500', 'JFK', 170.0, 'AVAILABLE'),
('JET017', 'USR003', 'Embraer Phenom 300', 'BER', 92.0, 'AVAILABLE'),
('JET018', 'USR003', 'Pilatus PC-24', 'FCO', 85.0, 'AVAILABLE'),
-- USR004 (5)
('JET019', 'USR004', 'Gulfstream G650', 'CDG', 150.0, 'AVAILABLE'),
('JET020', 'USR004', 'HondaJet', 'ZRH', 80.0, 'AVAILABLE'),
('JET021', 'USR004', 'Cessna Citation Latitude', 'LHR', 110.0, 'AVAILABLE'),
('JET022', 'USR004', 'Bombardier Global 7500', 'MAD', 165.0, 'AVAILABLE'),
('JET023', 'USR004', 'Embraer Phenom 300', 'LIN', 90.0, 'AVAILABLE');

-- 6. VOLI (Storico e prenotazioni future)
INSERT INTO voli (id, iata_partenza, iata_arrivo, jet_id, user_id, data, durata, costo, posti) VALUES 
('FL001', 'FCO', 'LHR', 'JET001', 'cliente',  '2026-04-10 09:00:00', 2.5, 12000.0, 4),
('FL002', 'LIN', 'CDG', 'JET002', 'cliente2', '2026-04-11 15:30:00', 1.5, 2500.0, 5),
('FL003', 'FCO', 'MAD', 'JET003', 'cliente3', '2026-04-12 10:00:00', 2.0, 3500.0, 2),
('FL004', 'CDG', 'JFK', 'JET004', 'cliente4', '2026-04-13 14:00:00', 7.5, 45000.0, 8),
('FL005', 'LHR', 'FCO', 'JET005', 'cliente',  '2026-04-14 11:00:00', 2.5, 6000.0, 3),
('FL006', 'MAD', 'LIN', 'JET006', 'cliente2', '2026-04-15 16:00:00', 2.2, 5500.0, 4),
('FL007', 'JFK', 'CDG', 'JET007', 'cliente3', '2026-04-16 20:00:00', 7.2, 48000.0, 10),
('FL008', 'LIN', 'ZRH', 'JET008', 'cliente4', '2026-04-17 09:00:00', 0.8, 1800.0, 2),
('FL009', 'ZRH', 'BER', 'JET009', 'cliente',  '2026-04-18 10:00:00', 1.2, 3200.0, 5),
('FL010', 'BER', 'FCO', 'JET010', 'cliente2', '2026-04-19 14:00:00', 2.1, 8500.0, 12),
('FL011', 'CDG', 'MAD', 'JET011', 'cliente3', '2026-04-20 11:00:00', 1.8, 3800.0, 4),
('FL012', 'LHR', 'LIN', 'JET012', 'cliente4', '2026-04-21 16:30:00', 1.6, 4200.0, 3),
('FL013', 'FCO', 'CDG', 'JET013', 'cliente',  '2026-04-22 09:00:00', 2.1, 9500.0, 10),
('FL014', 'MAD', 'JFK', 'JET014', 'cliente2', '2026-04-23 10:00:00', 7.8, 15000.0, 2),
('FL015', 'LIN', 'LHR', 'JET015', 'cliente3', '2026-04-24 14:00:00', 1.8, 3800.0, 6),
('FL016', 'JFK', 'FCO', 'JET016', 'cliente4', '2026-04-25 20:00:00', 8.5, 55000.0, 15),
('FL017', 'BER', 'CDG', 'JET017', 'cliente',  '2026-04-26 11:00:00', 1.5, 3400.0, 4),
('FL018', 'FCO', 'ZRH', 'JET018', 'cliente2', '2026-04-27 15:00:00', 1.4, 2800.0, 3),
('FL019', 'CDG', 'LIN', 'JET019', 'cliente3', '2026-04-28 09:00:00', 1.3, 8500.0, 12),
('FL020', 'ZRH', 'LHR', 'JET020', 'cliente4', '2026-04-29 10:00:00', 1.5, 2400.0, 4),
('FL021', 'LHR', 'MAD', 'JET021', 'cliente',  '2026-04-30 14:00:00', 2.1, 4500.0, 6),
('FL022', 'MAD', 'BER', 'JET022', 'cliente2', '2026-05-01 11:00:00', 2.3, 9000.0, 14),
('FL023', 'LIN', 'FCO', 'JET023', 'cliente3', '2026-05-02 16:00:00', 1.1, 2800.0, 5);
