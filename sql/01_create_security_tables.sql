-- Section 5 : tables attendues par JdbcUserDetailsManager (schema standard de Spring Security).
-- A executer manuellement sur la base employee_directory (ddl-auto reste "validate").

CREATE TABLE users (
    username VARCHAR(50)  NOT NULL PRIMARY KEY,
    password VARCHAR(500) NOT NULL,
    enabled  BOOLEAN      NOT NULL
);

CREATE TABLE authorities (
    username  VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,
    CONSTRAINT fk_authorities_users FOREIGN KEY (username) REFERENCES users (username),
    UNIQUE KEY ix_auth_username (username, authority)
);
