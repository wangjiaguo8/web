-- MySQL dump 10.13  Distrib 8.0.39, for Win64 (x86_64)
--
-- Host: localhost    Database: personal_web
-- ------------------------------------------------------
-- Server version	8.0.39

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `documents`
--

DROP TABLE IF EXISTS `documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `documents` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `html_content` longtext COLLATE utf8mb4_unicode_ci,
  `title` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `uuid_filename` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKkxttj4tp5le2uth212lu49vny` (`user_id`),
  CONSTRAINT `FKkxttj4tp5le2uth212lu49vny` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `documents`
--

LOCK TABLES `documents` WRITE;
/*!40000 ALTER TABLE `documents` DISABLE KEYS */;
INSERT INTO `documents` VALUES (1,'2026-06-09 05:02:22.853766','<html><body><h1>Test</h1></body></html>','doc.html','63515936-4694-4731-8f08-ed97f0e3ca22.html',5);
/*!40000 ALTER TABLE `documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `files`
--

DROP TABLE IF EXISTS `files`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `files` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `file_size` bigint DEFAULT NULL,
  `file_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `original_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `uuid_filename` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `is_shared` bit(1) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKdgr5hx49828s5vhjo1s8q3wdp` (`user_id`),
  CONSTRAINT `FKdgr5hx49828s5vhjo1s8q3wdp` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `files`
--

LOCK TABLES `files` WRITE;
/*!40000 ALTER TABLE `files` DISABLE KEYS */;
INSERT INTO `files` VALUES (21,'2026-06-15 01:57:33.867084',86175,'image/jpeg','169224460733216922446076.jpg','8ceb948d-f42e-45d6-8de8-7966d65a8221.jpg',3,_binary ''),(22,'2026-06-15 01:57:37.802640',1432086,'image/jpeg','wallhaven-7pxkdv.jpg','fea04010-684d-49c1-a3e6-ddc0e858f17f.jpg',3,_binary ''),(25,'2026-06-15 02:04:06.367603',1432086,'image/jpeg','wallhaven-7pxkdv.jpg','68a3536c-7895-45c1-b2aa-1d179ca7ef38.jpg',5,_binary '');
/*!40000 ALTER TABLE `files` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `music`
--

DROP TABLE IF EXISTS `music`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `music` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `artist` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `file_size` bigint DEFAULT NULL,
  `title` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `uuid_filename` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKd4k1afl8dooh2644f3ei3nv9u` (`user_id`),
  CONSTRAINT `FKd4k1afl8dooh2644f3ei3nv9u` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `music`
--

LOCK TABLES `music` WRITE;
/*!40000 ALTER TABLE `music` DISABLE KEYS */;
INSERT INTO `music` VALUES (3,'未知','2026-06-15 01:41:35.269083',8109547,'7opy_BT07 - 晚风','2586578d-0eb7-4fb0-9572-338c68aa219a.mp3',5),(4,'未知','2026-06-15 03:30:18.170212',7417824,'Ice Paper - 心如止水','0d4239ea-cd79-490d-b89a-a494b91a8e94.mp3',5),(5,'未知','2026-06-15 03:30:22.134002',41869770,'程响 - 世界这么大还是遇见你','eb0cf9b8-3d3d-4d61-a427-adc39809973c.wav',5),(6,'未知','2026-06-15 03:30:27.975828',41214140,'G.E.M.邓紫棋-光年之外','54b0c070-7e10-4862-b5dd-594c82b75151.wav',5),(7,'未知','2026-06-15 03:32:05.635727',2775213,'LBI利比 - 小城夏天','e7144c3a-23bf-493f-86f3-0148f2fbe40a.mp3',5),(8,'未知','2026-06-15 03:32:10.146752',17493786,'IN-K_王忻辰_苏星婕-落日与晚风','bc7be57d-e3b6-405c-87ec-623706abd144.flac',5),(9,'未知','2026-06-15 03:32:18.777348',17493786,'IN-K_王忻辰_苏星婕-落日与晚风','304cdea7-ebed-4bde-acdd-171d00062c8a.flac',5),(10,'未知','2026-06-15 03:32:22.838357',7417824,'Ice Paper - 心如止水','af196e41-f50b-4529-b8d6-58ba78f8e2f1.mp3',5),(11,'未知','2026-06-15 03:32:27.373455',31776770,'零一九零贰-忘川彼岸','906320a4-69a9-42fc-be0b-714d782fadb1.wav',5),(12,'未知','2026-06-15 03:32:30.900486',3271075,'难却 - 平生不晚','53dc5a2d-9e84-4520-9279-bd963afbdbc1.mp3',5),(13,'未知','2026-06-15 03:32:44.368536',4034687,'一吻天荒','7776b0c3-55f4-44bf-9ac9-67b65ca2d7a8.mp3',5);
/*!40000 ALTER TABLE `music` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` enum('ROLE_ADMIN','ROLE_USER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (3,'2026-06-15 01:16:24.049522','$2a$10$zxZ0DVQzbtL4ypMv5wkmgu.mkEkPpZJTb0e3vT2zEmuRV9yIkbEJK','ROLE_USER','qwer'),(4,'2026-06-15 01:17:22.477350','$2a$10$qb4myEiv/OThOQYNgRXjK.MeZqvyZC2rw8kGExdPoIMqHZXkB4e56','ROLE_USER','asdf'),(5,'2026-06-15 01:48:28.670516','$2a$10$svOUSuqZYdgHcvcQpCUdZebKpCRtOwYW7tSRfT/vvo6ffk8.QqChW','ROLE_ADMIN','wjgroot');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-16 19:53:47