-- Section 5 : utilisateurs de demonstration. Mot de passe unique pour les trois : test123.
-- Hash BCrypt genere reellement avec BCryptPasswordEncoder (jamais invente a la main).
-- Le prefixe {bcrypt} est celui attendu par le DelegatingPasswordEncoder par defaut de Spring Security.

INSERT INTO users (username, password, enabled) VALUES
    ('john',  '{bcrypt}$2a$10$M94aWMwrDggMK/vQ0c0oOeD03ZJj/S1AOJ5cnV6QlLh5HJBts4hY.', true),
    ('mary',  '{bcrypt}$2a$10$15Nfr7uu3TKJpP/9nbcBM.La1Xm8Npz/6ZkM/uE30LIK4wRNoKfua', true),
    ('susan', '{bcrypt}$2a$10$POZ43BgHyLg4wNcSXn5GTuklDKbBG7MH0YYE3Q9Boun84ub6Qc1fO', true);

INSERT INTO authorities (username, authority) VALUES
    ('john',  'ROLE_EMPLOYEE'),
    ('mary',  'ROLE_EMPLOYEE'),
    ('mary',  'ROLE_MANAGER'),
    ('susan', 'ROLE_EMPLOYEE'),
    ('susan', 'ROLE_MANAGER'),
    ('susan', 'ROLE_ADMIN');
