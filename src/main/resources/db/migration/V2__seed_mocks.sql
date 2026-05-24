INSERT INTO users (id, nome, email, telefone) VALUES
    (1, 'Eduardo Cliente',  'cliente@empresa.com',    '11999990001'),
    (2, 'Marcos Motorista', 'motorista1@empresa.com', '11999990002'),
    (3, 'Juliana Motorista','motorista2@empresa.com', '11999990003');

INSERT INTO client_profiles (user_id) VALUES (1);

INSERT INTO driver_profiles (user_id, cnh, ativo) VALUES
    (2, '12345678901', TRUE),
    (3, '98765432109', TRUE);

SELECT setval('users_id_seq', 3);
