CREATE DATABASE IF NOT EXISTS hostel_db;
USE hostel_db;
CREATE TABLE IF NOT EXISTS student(
 student_id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL,
 email VARCHAR(100), phone VARCHAR(15), course VARCHAR(60), address VARCHAR(255));
CREATE TABLE IF NOT EXISTS room(
 room_id INT AUTO_INCREMENT PRIMARY KEY, room_number VARCHAR(10) NOT NULL UNIQUE,
 capacity INT NOT NULL CHECK (capacity>0), rent DECIMAL(10,2) NOT NULL,
 available_beds INT NOT NULL CHECK (available_beds>=0));
CREATE TABLE IF NOT EXISTS allocation(
 allocation_id INT AUTO_INCREMENT PRIMARY KEY, student_id INT NOT NULL, room_id INT NOT NULL,
 allocation_date DATE NOT NULL,
 FOREIGN KEY(student_id) REFERENCES student(student_id),
 FOREIGN KEY(room_id) REFERENCES room(room_id));
CREATE TABLE IF NOT EXISTS fee(
 fee_id INT AUTO_INCREMENT PRIMARY KEY, student_id INT NOT NULL, amount DECIMAL(10,2) NOT NULL,
 payment_date DATE NOT NULL, status VARCHAR(20) NOT NULL,
 FOREIGN KEY(student_id) REFERENCES student(student_id));
