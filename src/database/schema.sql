-- Railway Reservation System Database Schema
-- SQLite Database Schema

CREATE DATABASE railway_reservation;
USE railway_reservation;

-- Trains Table
CREATE TABLE IF NOT EXISTS trains (
    train_id INTEGER PRIMARY KEY,
    train_name TEXT NOT NULL,
    source TEXT NOT NULL,
    destination TEXT NOT NULL,
    total_seats INTEGER NOT NULL,
    available_seats INTEGER NOT NULL,
    ticket_price REAL NOT NULL
);

-- Passengers Table
CREATE TABLE IF NOT EXISTS passengers (
    passenger_id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    age INTEGER NOT NULL,
    email TEXT NOT NULL,
    phone TEXT NOT NULL,
    balance REAL NOT NULL
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
    train_id INTEGER NOT NULL,
    passenger_id INTEGER NOT NULL,
    number_of_tickets INTEGER NOT NULL,
    total_amount REAL NOT NULL,
    booking_time TEXT NOT NULL,
    status TEXT NOT NULL,
    FOREIGN KEY (train_id) REFERENCES trains(train_id),
    FOREIGN KEY (passenger_id) REFERENCES passengers(passenger_id)
);

-- No sample data. Use GUI or SQL to insert trains and passengers.

-- Sample Indian Trains (seed data)
REPLACE INTO trains (train_id, train_name, source, destination, total_seats, available_seats, ticket_price) VALUES
    (201, 'Rajdhani Express', 'New Delhi', 'Mumbai Central', 100, 100, 2450.00),
    (202, 'Shatabdi Express', 'New Delhi', 'Lucknow', 120, 120, 1550.00),
    (203, 'Duronto Express', 'Mumbai Central', 'Howrah', 90, 90, 2850.00),
    (204, 'Gatimaan Express', 'New Delhi', 'Agra Cantt', 80, 80, 750.00),
    (205, 'Vande Bharat', 'Chennai Central', 'Bengaluru', 110, 110, 1650.00),
    (206, 'Intercity Express', 'Hyderabad', 'Pune', 100, 100, 1200.00),
    (207, 'Jan Shatabdi', 'Ahmedabad', 'Surat', 130, 130, 680.00),
    (208, 'Kashi Vishwanath', 'Varanasi', 'New Delhi', 140, 140, 1350.00),
    (209, 'Kolkata Mail', 'Howrah', 'Mumbai CST', 100, 100, 2300.00),
    (210, 'Kerala Express', 'Thiruvananthapuram', 'New Delhi', 120, 120, 2700.00),
    (211, 'Avantika Express', 'Mumbai Central', 'Indore', 90, 90, 1450.00),
    (212, 'Ajmer Shatabdi', 'New Delhi', 'Ajmer', 100, 100, 1600.00),
    (213, 'Guwahati Express', 'Guwahati', 'Kolkata', 110, 110, 1750.00),
    (214, 'Deccan Queen', 'Pune', 'Mumbai CST', 120, 120, 900.00);

