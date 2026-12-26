CREATE DATABASE IF NOT EXISTS airlineweb
CHARACTER SET utf8mb4;

USE airlineweb;

CREATE TABLE IF NOT EXISTS users (
    uid INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    phone BIGINT NOT NULL UNIQUE,
    email VARCHAR(80) NOT NULL,
    password VARCHAR(255) NOT NULL,
    date DATETIME DEFAULT CURRENT_TIMESTAMP,
    role VARCHAR(10) NOT NULL DEFAULT 'USER'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS flights (
    fid INT PRIMARY KEY AUTO_INCREMENT,
    flight_no VARCHAR(10) NOT NULL,
    source VARCHAR(30) NOT NULL,
    destination VARCHAR(30) NOT NULL,
    travel_date DATE NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    UNIQUE KEY unique_flight (flight_no, travel_date),
    CHECK (price > 0),
    CHECK (total_seats > 0),
    CHECK (available_seats BETWEEN 0 AND total_seats)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bookings (
    bid INT PRIMARY KEY AUTO_INCREMENT,
    pnr VARCHAR(6) NOT NULL UNIQUE,
    uid INT NOT NULL,
    fid INT NOT NULL,
    seats_booked INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(10) DEFAULT 'CONFIRMED',
    booked_on DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (uid) REFERENCES users(uid),
    FOREIGN KEY (fid) REFERENCES flights(fid),
    CHECK (seats_booked BETWEEN 1 AND 9)
) ENGINE=InnoDB;

INSERT IGNORE INTO flights
(flight_no, source, destination, travel_date,
 price, total_seats, available_seats)
VALUES
('SR101','Bengaluru','Mumbai',
 CURRENT_DATE + INTERVAL 2 DAY,4299,60,60),
('SR102','Bengaluru','Mumbai',
 CURRENT_DATE + INTERVAL 3 DAY,5199,80,80),
('SR205','Bengaluru','Delhi',
 CURRENT_DATE + INTERVAL 3 DAY,6499,70,70),
('SR310','Mumbai','Bengaluru',
 CURRENT_DATE + INTERVAL 4 DAY,4599,60,60),
('SR404','Bengaluru','Goa',
 CURRENT_DATE + INTERVAL 2 DAY,3299,40,40),
('SR510','Delhi','Bengaluru',
 CURRENT_DATE + INTERVAL 5 DAY,5999,70,70);