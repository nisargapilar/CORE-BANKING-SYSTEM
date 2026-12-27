CREATE TABLE users (
    username VARCHAR(50) PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL
);
ALTER TABLE accounts ADD COLUMN owner VARCHAR(50) REFERENCES users(username);