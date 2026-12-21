CREATE DATABASE IF NOT EXISTS TravelMateDB;
USE TravelMateDB;

CREATE TABLE IF NOT EXISTS Customer (
  CustomerID INT PRIMARY KEY AUTO_INCREMENT,
  FirstName VARCHAR(50) NOT NULL,
  LastName VARCHAR(50) NOT NULL,
  Email VARCHAR(100) NOT NULL UNIQUE,
  PassportNumber VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS Flight (
  FlightID INT PRIMARY KEY AUTO_INCREMENT,
  FlightNumber VARCHAR(20) NOT NULL,
  Origin VARCHAR(50) NOT NULL,
  Destination VARCHAR(50) NOT NULL,
  DepartureTime DATETIME NOT NULL,
  SeatsAvailable INT NOT NULL CHECK (SeatsAvailable >= 0),
  Price DECIMAL(10,2) NOT NULL CHECK (Price >= 0)
);

CREATE TABLE IF NOT EXISTS Hotel (
  HotelID INT PRIMARY KEY AUTO_INCREMENT,
  HotelName VARCHAR(100) NOT NULL,
  City VARCHAR(50) NOT NULL,
  RoomsAvailable INT NOT NULL CHECK (RoomsAvailable >= 0),
  PricePerNight DECIMAL(10,2) NOT NULL CHECK (PricePerNight >= 0)
);

CREATE TABLE IF NOT EXISTS Tour (
  TourID INT PRIMARY KEY AUTO_INCREMENT,
  TourName VARCHAR(100) NOT NULL,
  City VARCHAR(50) NOT NULL,
  SlotsAvailable INT NOT NULL CHECK (SlotsAvailable >= 0),
  Price DECIMAL(10,2) NOT NULL CHECK (Price >= 0)
);

CREATE TABLE IF NOT EXISTS Booking (
  BookingID INT PRIMARY KEY AUTO_INCREMENT,
  CustomerID INT NOT NULL,
  BookingDate DATE NOT NULL,
  BookingType VARCHAR(20) NOT NULL,
  ReferenceID INT NOT NULL,
  Status VARCHAR(20) NOT NULL DEFAULT 'Confirmed',
  TotalAmount DECIMAL(10,2) NOT NULL CHECK (TotalAmount >= 0),
  CONSTRAINT fk_booking_customer FOREIGN KEY (CustomerID)
    REFERENCES Customer(CustomerID)
);

CREATE TABLE IF NOT EXISTS Payment (
  PaymentID INT PRIMARY KEY AUTO_INCREMENT,
  BookingID INT NOT NULL,
  AmountPaid DECIMAL(10,2) NOT NULL CHECK (AmountPaid >= 0),
  PaymentDate DATE NOT NULL,
  Method VARCHAR(30) NOT NULL,
  CONSTRAINT fk_payment_booking FOREIGN KEY (BookingID)
    REFERENCES Booking(BookingID)
);

INSERT INTO Customer (FirstName,LastName,Email,PassportNumber) VALUES
('Arun','Kumar','arun1@example.com','P100001'),('Bala','Raj','bala2@example.com','P100002'),
('Charan','Das','charan3@example.com','P100003'),('Divya','Ravi','divya4@example.com','P100004'),
('Ezhil','M','ezhil5@example.com','P100005'),('Farhan','Ali','farhan6@example.com','P100006'),
('Gokul','S','gokul7@example.com','P100007'),('Hari','Prasad','hari8@example.com','P100008'),
('Indhu','K','indhu9@example.com','P100009'),('Jeeva','N','jeeva10@example.com','P100010');

INSERT INTO Flight (FlightNumber,Origin,Destination,DepartureTime,SeatsAvailable,Price) VALUES
('TM101','Chennai','Delhi','2027-01-10 08:00:00',25,5200),('TM102','Chennai','Mumbai','2027-01-11 09:00:00',20,4800),
('TM103','Bengaluru','Hyderabad','2027-01-12 10:00:00',18,3500),('TM104','Delhi','Chennai','2027-01-13 11:00:00',30,5500),
('TM105','Mumbai','Goa','2027-01-14 12:00:00',15,2900),('TM106','Chennai','Kochi','2027-01-15 13:00:00',22,3100),
('TM107','Hyderabad','Pune','2027-01-16 14:00:00',17,3300),('TM108','Kolkata','Delhi','2027-01-17 15:00:00',19,5100),
('TM109','Coimbatore','Chennai','2027-01-18 16:00:00',21,2600),('TM110','Jaipur','Mumbai','2027-01-19 17:00:00',16,4400);

INSERT INTO Hotel (HotelName,City,RoomsAvailable,PricePerNight) VALUES
('Grand Residency','Chennai',12,2500),('City Comfort','Delhi',8,3200),('Lake View','Udaipur',6,4100),
('Palm Stay','Goa',15,3800),('Royal Inn','Jaipur',9,2900),('Metro Suites','Mumbai',14,4500),
('Green Park','Coimbatore',11,2200),('Ocean Pearl','Kochi',7,3600),('Hill Resort','Ooty',10,4000),
('Sunrise Hotel','Bengaluru',13,3000);

INSERT INTO Tour (TourName,City,SlotsAvailable,Price) VALUES
('Marina Heritage Walk','Chennai',20,500),('Red Fort Tour','Delhi',12,900),
('Backwater Cruise','Kochi',10,1800),('Ooty Hills Tour','Ooty',15,1500),
('Goa Beach Tour','Goa',18,1200),('Jaipur Palace Tour','Jaipur',9,1100),
('Mumbai City Tour','Mumbai',14,1300),('Mysore Heritage Tour','Mysuru',16,1000),
('Kodaikanal Nature Tour','Kodaikanal',8,1600),('Hyderabad Food Walk','Hyderabad',11,800);

INSERT INTO Booking (CustomerID,BookingDate,BookingType,ReferenceID,Status,TotalAmount) VALUES
(1,'2026-12-01','FLIGHT',1,'Confirmed',5200),(2,'2026-12-02','HOTEL',1,'Confirmed',2500),
(3,'2026-12-03','TOUR',1,'Confirmed',500),(4,'2026-12-04','FLIGHT',2,'Confirmed',4800),
(5,'2026-12-05','HOTEL',2,'Cancelled',3200),(6,'2026-12-06','TOUR',2,'Confirmed',900),
(7,'2026-12-07','FLIGHT',3,'Confirmed',3500),(8,'2026-12-08','HOTEL',3,'Confirmed',4100),
(9,'2026-12-09','TOUR',3,'Confirmed',1800),(10,'2026-12-10','FLIGHT',4,'Confirmed',5500);

INSERT INTO Payment (BookingID,AmountPaid,PaymentDate,Method) VALUES
(1,5200,'2026-12-01','UPI'),(2,2500,'2026-12-02','Card'),(3,500,'2026-12-03','UPI'),
(4,4800,'2026-12-04','NetBanking'),(5,3200,'2026-12-05','Card'),(6,900,'2026-12-06','UPI'),
(7,3500,'2026-12-07','UPI'),(8,4100,'2026-12-08','Card'),(9,1800,'2026-12-09','Cash'),
(10,5500,'2026-12-10','UPI');

-- Safe optional workflow columns for existing installations.
-- Run these only once; MySQL may reject a repeated ADD COLUMN statement.
ALTER TABLE Booking
  ADD COLUMN Quantity INT NOT NULL DEFAULT 1,
  ADD COLUMN RefundAmount DECIMAL(10,2) NULL,
  ADD COLUMN PaymentStatus VARCHAR(20) NOT NULL DEFAULT 'Pending',
  ADD COLUMN HoldExpiresAt DATETIME NULL;
