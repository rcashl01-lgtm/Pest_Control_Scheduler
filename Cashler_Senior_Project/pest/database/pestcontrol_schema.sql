-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: pestcontroldb
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `CustomerID` int NOT NULL AUTO_INCREMENT,
  `FirstName` varchar(50) NOT NULL,
  `LastName` varchar(50) NOT NULL,
  `PhoneNum` varchar(15) NOT NULL,
  `EmailAddr` varchar(50) DEFAULT NULL,
  `HomeAddr` varchar(150) NOT NULL,
  `BillAddr` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`CustomerID`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (2,'John','Johnson','123-456-7890','john@email.com','123 Main St','123 Main St'),(3,'Bill','Joe','123-456-7890','bill@joe.com','123 Main St','123 Main St');
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `onetimeservices`
--

DROP TABLE IF EXISTS `onetimeservices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `onetimeservices` (
  `OneTimeID` int NOT NULL AUTO_INCREMENT,
  `CustomerID` int NOT NULL,
  `ServiceID` int DEFAULT NULL,
  `ServiceDate` date NOT NULL,
  `Technician` varchar(20) NOT NULL,
  `Price` decimal(10,2) NOT NULL,
  `ServiceTime` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`OneTimeID`),
  KEY `CustomerID` (`CustomerID`),
  CONSTRAINT `onetimeservices_ibfk_1` FOREIGN KEY (`CustomerID`) REFERENCES `customers` (`CustomerID`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `onetimeservices`
--

LOCK TABLES `onetimeservices` WRITE;
/*!40000 ALTER TABLE `onetimeservices` DISABLE KEYS */;
INSERT INTO `onetimeservices` VALUES (2,3,1,'2026-02-09','Jimmy',78.00,'8:00');
/*!40000 ALTER TABLE `onetimeservices` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recurringservices`
--

DROP TABLE IF EXISTS `recurringservices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recurringservices` (
  `RecurrID` int NOT NULL AUTO_INCREMENT,
  `CustomerID` int NOT NULL,
  `ServiceID` int DEFAULT NULL,
  `ProgramID` varchar(10) NOT NULL,
  `Frequency` enum('Monthly','Quarterly') NOT NULL,
  `StartDate` date NOT NULL,
  `Price` decimal(10,2) NOT NULL,
  `NextServiceDate` date NOT NULL,
  `ServiceTime` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`RecurrID`),
  KEY `CustomerID` (`CustomerID`),
  CONSTRAINT `recurringservices_ibfk_1` FOREIGN KEY (`CustomerID`) REFERENCES `customers` (`CustomerID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recurringservices`
--

LOCK TABLES `recurringservices` WRITE;
/*!40000 ALTER TABLE `recurringservices` DISABLE KEYS */;
/*!40000 ALTER TABLE `recurringservices` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `services`
--

DROP TABLE IF EXISTS `services`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `services` (
  `ServiceID` int NOT NULL AUTO_INCREMENT,
  `ServiceName` varchar(100) NOT NULL,
  `DefaultPrice` decimal(10,2) NOT NULL,
  PRIMARY KEY (`ServiceID`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `services`
--

LOCK TABLES `services` WRITE;
/*!40000 ALTER TABLE `services` DISABLE KEYS */;
INSERT INTO `services` VALUES (1,'General Pest Control',78.00),(2,'Wasp Control',225.00),(3,'Rodent Control',225.00),(4,'Termite Control',650.00);
/*!40000 ALTER TABLE `services` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-02-09 15:07:55
