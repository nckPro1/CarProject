-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: carrental_viet4
-- ------------------------------------------------------
-- Server version	8.0.41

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
-- Table structure for table `address`
--

DROP TABLE IF EXISTS `address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `address` (
  `address_id` bigint NOT NULL AUTO_INCREMENT,
  `address_number` varchar(255) NOT NULL,
  `createdAt` datetime(6) NOT NULL,
  `updatedAt` datetime(6) NOT NULL,
  `version` bigint DEFAULT NULL,
  `ward_code` int NOT NULL,
  `ward_id` int NOT NULL,
  PRIMARY KEY (`address_id`),
  KEY `idx_address_ward` (`ward_code`),
  KEY `FK3q251qdjola2i2ij4ktpw8lxp` (`ward_id`),
  CONSTRAINT `FK3q251qdjola2i2ij4ktpw8lxp` FOREIGN KEY (`ward_id`) REFERENCES `ward` (`ward_code`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `booking`
--

DROP TABLE IF EXISTS `booking`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `booking` (
  `booking_id` bigint NOT NULL AUTO_INCREMENT,
  `booking_number` varchar(255) DEFAULT NULL,
  `comments` varchar(500) DEFAULT NULL,
  `createdAt` datetime(6) NOT NULL,
  `deposit` decimal(38,2) NOT NULL,
  `end_date` datetime(6) NOT NULL,
  `paymentMethod` enum('BANK_TRANSFER','CASH','MY_WALLET') DEFAULT NULL,
  `pricePerDay` decimal(38,2) NOT NULL,
  `rating` int DEFAULT NULL,
  `start_date` datetime(6) NOT NULL,
  `status` enum('CANCELLED','COMPLETED','CONFIRMED','IN_PROGRESS','PENDING_DEPOSIT','PENDING_PAYMENT','PENDING_REVIEW') NOT NULL,
  `totalCost` decimal(38,2) NOT NULL,
  `updatedAt` datetime(6) NOT NULL,
  `version` bigint DEFAULT NULL,
  `car_id` bigint NOT NULL,
  `driver_id` bigint DEFAULT NULL,
  `renter_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`booking_id`),
  UNIQUE KEY `UKhqfshkg76p0mc7jfjru8ftmkj` (`booking_number`),
  KEY `idx_booking_status` (`status`),
  KEY `idx_booking_user` (`user_id`),
  KEY `idx_booking_car` (`car_id`),
  KEY `idx_booking_dates` (`start_date`,`end_date`),
  KEY `FK9g6na90amcs64n8p0o0eleigg` (`driver_id`),
  KEY `FKn4t85temimh525y8i3lu5raqp` (`renter_id`),
  CONSTRAINT `FK128686spaxk6s1xffsqyb2fix` FOREIGN KEY (`car_id`) REFERENCES `car` (`car_id`),
  CONSTRAINT `FK83pqqkwli75vqt40o2ve6r4x7` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `FK9g6na90amcs64n8p0o0eleigg` FOREIGN KEY (`driver_id`) REFERENCES `driver` (`driver_id`),
  CONSTRAINT `FKn4t85temimh525y8i3lu5raqp` FOREIGN KEY (`renter_id`) REFERENCES `renter` (`renter_id`),
  CONSTRAINT `booking_chk_1` CHECK (((`rating` >= 1) and (`rating` <= 5)))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `car`
--

DROP TABLE IF EXISTS `car`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `car` (
  `car_id` bigint NOT NULL AUTO_INCREMENT,
  `carDescription` varchar(255) DEFAULT NULL,
  `deposit` decimal(38,2) DEFAULT NULL,
  `fuel` enum('DIESEL','GASOLINE') DEFAULT NULL,
  `fuel_consumption` double DEFAULT NULL,
  `has_bluetooth` bit(1) DEFAULT NULL,
  `has_camera` bit(1) DEFAULT NULL,
  `has_child_lock` bit(1) DEFAULT NULL,
  `has_child_seat` bit(1) DEFAULT NULL,
  `has_dvd` bit(1) DEFAULT NULL,
  `has_gps` bit(1) DEFAULT NULL,
  `has_sun_roof` bit(1) DEFAULT NULL,
  `has_usb` bit(1) DEFAULT NULL,
  `license_plate_number` varchar(255) DEFAULT NULL,
  `mileage` int DEFAULT NULL,
  `no_food` bit(1) DEFAULT NULL,
  `no_pet` bit(1) DEFAULT NULL,
  `no_smoking` bit(1) DEFAULT NULL,
  `other_term` bit(1) DEFAULT NULL,
  `other_term_description` varchar(255) DEFAULT NULL,
  `price_per_day` decimal(38,2) DEFAULT NULL,
  `prodYear` int DEFAULT NULL,
  `seats` int DEFAULT NULL,
  `status` enum('AVAILABLE','BOOKING','STOPPING') NOT NULL,
  `transmission` enum('AUTOMATIC','MANUAL') DEFAULT NULL,
  `version` bigint DEFAULT NULL,
  `address_id` bigint DEFAULT NULL,
  `brand_id` bigint DEFAULT NULL,
  `color_id` bigint DEFAULT NULL,
  `model_id` bigint DEFAULT NULL,
  `owner_id` bigint DEFAULT NULL,
  PRIMARY KEY (`car_id`),
  UNIQUE KEY `UKi14boffphqphstjjjx4oep8gu` (`license_plate_number`),
  KEY `idx_car_status` (`status`),
  KEY `idx_car_owner` (`owner_id`),
  KEY `idx_car_license` (`license_plate_number`),
  KEY `FKdjugdm6544bt9nrrm3d7o6t82` (`address_id`),
  KEY `FKhvf16kiok5ckcj2bqijtkjy5j` (`brand_id`),
  KEY `FKnfeml0l41yy42gfskcm9n0pb8` (`color_id`),
  KEY `FKi027tbmcfwu5ynwhjt8tesjib` (`model_id`),
  CONSTRAINT `FK88jtujmmkxtqp64twril88exr` FOREIGN KEY (`owner_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `FKdjugdm6544bt9nrrm3d7o6t82` FOREIGN KEY (`address_id`) REFERENCES `address` (`address_id`),
  CONSTRAINT `FKhvf16kiok5ckcj2bqijtkjy5j` FOREIGN KEY (`brand_id`) REFERENCES `car_brand` (`id`),
  CONSTRAINT `FKi027tbmcfwu5ynwhjt8tesjib` FOREIGN KEY (`model_id`) REFERENCES `car_model` (`id`),
  CONSTRAINT `FKnfeml0l41yy42gfskcm9n0pb8` FOREIGN KEY (`color_id`) REFERENCES `car_color` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `car_brand`
--

DROP TABLE IF EXISTS `car_brand`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `car_brand` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `car_color`
--

DROP TABLE IF EXISTS `car_color`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `car_color` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKpmea6dtcobdu8wxtohfqc4a8b` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `car_model`
--

DROP TABLE IF EXISTS `car_model`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `car_model` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `brand_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKkjuahqawslw96v9vehbngtuti` (`brand_id`),
  CONSTRAINT `FKkjuahqawslw96v9vehbngtuti` FOREIGN KEY (`brand_id`) REFERENCES `car_brand` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=375 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cardocument`
--

DROP TABLE IF EXISTS `cardocument`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cardocument` (
  `doc_id` bigint NOT NULL AUTO_INCREMENT,
  `createdAt` datetime(6) NOT NULL,
  `document_data` longblob NOT NULL,
  `documentName` varchar(255) NOT NULL,
  `documentType` enum('INSPECTION','INSURANCE','REGISTRATION') NOT NULL,
  `documentTypeMime` varchar(255) NOT NULL,
  `updatedAt` datetime(6) NOT NULL,
  `verification_status` enum('PENDING','REJECTED','VERIFIED') NOT NULL,
  `version` bigint DEFAULT NULL,
  `car_id` bigint NOT NULL,
  PRIMARY KEY (`doc_id`),
  KEY `idx_car_doc_car` (`car_id`),
  KEY `idx_car_doc_status` (`verification_status`),
  CONSTRAINT `FKhu4a6b583yqmdoq8p2bx5tw05` FOREIGN KEY (`car_id`) REFERENCES `car` (`car_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `carimage`
--

DROP TABLE IF EXISTS `carimage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carimage` (
  `image_id` bigint NOT NULL AUTO_INCREMENT,
  `createdAt` datetime(6) NOT NULL,
  `image_data` longblob NOT NULL,
  `imageName` varchar(255) NOT NULL,
  `image_type` enum('BACK','FRONT','LEFT','RIGHT') NOT NULL,
  `imageTypeMime` varchar(255) NOT NULL,
  `updatedAt` datetime(6) NOT NULL,
  `version` bigint DEFAULT NULL,
  `car_id` bigint NOT NULL,
  PRIMARY KEY (`image_id`),
  KEY `idx_car_image_car` (`car_id`),
  KEY `idx_car_image_type` (`image_type`),
  CONSTRAINT `FKcc3lp4swckfrwj6ci1vehkux4` FOREIGN KEY (`car_id`) REFERENCES `car` (`car_id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `driver`
--

DROP TABLE IF EXISTS `driver`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `driver` (
  `driver_id` bigint NOT NULL AUTO_INCREMENT,
  `createdAt` datetime(6) NOT NULL,
  `date_of_birth` date NOT NULL,
  `driving_license` longblob NOT NULL,
  `email` varchar(255) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `national_id` varchar(255) NOT NULL,
  `phone_number` varchar(255) NOT NULL,
  `updatedAt` datetime(6) NOT NULL,
  `version` bigint DEFAULT NULL,
  `address_id` bigint NOT NULL,
  PRIMARY KEY (`driver_id`),
  UNIQUE KEY `UK68ekfhahk0jnvnjivqu1xykoe` (`national_id`),
  UNIQUE KEY `UK7b7y8ab1s192kdgvp0fytlxkx` (`phone_number`),
  KEY `idx_driver_national_id` (`national_id`),
  KEY `idx_driver_phone` (`phone_number`),
  KEY `idx_driver_address` (`address_id`),
  CONSTRAINT `FK5wg7amgukwm601ur5t8r7p81q` FOREIGN KEY (`address_id`) REFERENCES `address` (`address_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `renter`
--

DROP TABLE IF EXISTS `renter`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `renter` (
  `renter_id` bigint NOT NULL AUTO_INCREMENT,
  `createdAt` datetime(6) NOT NULL,
  `date_of_birth` date NOT NULL,
  `driving_license` longblob NOT NULL,
  `email` varchar(255) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `national_id` varchar(255) NOT NULL,
  `phone_number` varchar(255) NOT NULL,
  `updatedAt` datetime(6) NOT NULL,
  `version` bigint DEFAULT NULL,
  `address_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`renter_id`),
  KEY `idx_renter_national_id` (`national_id`),
  KEY `idx_renter_phone` (`phone_number`),
  KEY `idx_renter_address` (`address_id`),
  KEY `FKrtjpd04yrmq94isre7msl7qm2` (`user_id`),
  CONSTRAINT `FKbtpqv6b23kig9q03o7f8swooa` FOREIGN KEY (`address_id`) REFERENCES `address` (`address_id`),
  CONSTRAINT `FKrtjpd04yrmq94isre7msl7qm2` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `transaction`
--

DROP TABLE IF EXISTS `transaction`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transaction` (
  `transaction_id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(15,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `status` enum('COMPLETED','FAILED','PENDING','REFUNDED') NOT NULL,
  `transaction_type` enum('OFFLINE_DEPOSIT_PAID','OFFLINE_DEPOSIT_RECEIVED','OFFLINE_FINAL_PAYMENT','OFFLINE_PAYMENT_RECEIVED','OFFSET_FINAL_PAYMENT','PAY_DEPOSIT','PAY_REMAINDER','PAY_REMAINING','RECEIVE_DEPOSIT','RECEIVE_EXCESS','RECEIVE_PAYMENT','RECEIVE_REFUND','REFUND_DEPOSIT','REFUND_EXCESS','TOP_UP','WITHDRAWAL') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint DEFAULT NULL,
  `booking_id` bigint DEFAULT NULL,
  `wallet_id` bigint NOT NULL,
  PRIMARY KEY (`transaction_id`),
  KEY `idx_transaction_wallet` (`wallet_id`),
  KEY `idx_transaction_booking` (`booking_id`),
  KEY `idx_transaction_type_status` (`transaction_type`,`status`),
  KEY `idx_transaction_created` (`created_at`),
  CONSTRAINT `FKnpi9pgs7g4e86optj3w18ap8f` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`booking_id`),
  CONSTRAINT `FKsh2hqlx50mwurnfhtnxsq20nt` FOREIGN KEY (`wallet_id`) REFERENCES `wallet` (`wallet_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `dob` date DEFAULT NULL,
  `driving_license` longblob,
  `email` varchar(255) NOT NULL,
  `full_name` varchar(255) NOT NULL,
  `national_id` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(255) NOT NULL,
  `role` enum('CAR_OWNER','CUSTOMER') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `address_id` bigint DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `UK8f9egnwceetj2aq0hwqd8togf` (`phone`),
  UNIQUE KEY `UKjby3f29r2nx7q8wohtx22gyh2` (`national_id`),
  UNIQUE KEY `UK25yqck53dyy0k1q261ncjxmw3` (`address_id`),
  KEY `idx_user_email` (`email`),
  KEY `idx_user_phone` (`phone`),
  KEY `idx_user_national_id` (`national_id`),
  CONSTRAINT `FKlq0qkm58rh351bb84y4o5c447` FOREIGN KEY (`address_id`) REFERENCES `address` (`address_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `wallet`
--

DROP TABLE IF EXISTS `wallet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wallet` (
  `wallet_id` bigint NOT NULL AUTO_INCREMENT,
  `balance` decimal(15,2) NOT NULL,
  `createdAt` datetime(6) NOT NULL,
  `updatedAt` datetime(6) NOT NULL,
  `version` bigint DEFAULT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`wallet_id`),
  UNIQUE KEY `UKh1jubb1flepu4hf03me7fmkej` (`user_id`),
  KEY `idx_wallet_user` (`user_id`),
  CONSTRAINT `FKc2q774wmaoxi1aqy83pkosxqi` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ward`
--

DROP TABLE IF EXISTS `ward`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ward` (
  `ward_code` int NOT NULL,
  `city_code` int NOT NULL,
  `city_province` varchar(100) NOT NULL,
  `district` varchar(100) NOT NULL,
  `district_code` int NOT NULL,
  `version` bigint DEFAULT NULL,
  `ward` varchar(100) NOT NULL,
  PRIMARY KEY (`ward_code`),
  KEY `idx_ward_code` (`ward_code`),
  KEY `idx_ward_district` (`district_code`),
  KEY `idx_ward_city` (`city_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-08-04  8:33:28
