CREATE DATABASE IF NOT EXISTS macilaci;
USE macilaci;

CREATE TABLE IF NOT EXISTS highscores (
    name VARCHAR(255) NOT NULL,
    score INT NOT NULL,
    elapsed_time INT NOT NULL
);
