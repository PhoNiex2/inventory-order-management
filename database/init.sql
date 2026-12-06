-- MySQL dump 10.13  Distrib 5.7.24, for osx11.1 (x86_64)
--
-- Host: localhost    Database: inventory_order_management
-- ------------------------------------------------------
-- Server version	9.2.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKt8o6pivur7nn124jehx7cygw5` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (2,'egdrf','Electronicssd');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `quantity` int NOT NULL,
  `reorder_level` int NOT NULL,
  `sku` varchar(50) NOT NULL,
  `category_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKfhmd06dsmj6k0n90swsh8ie9g` (`sku`),
  KEY `FKog2rp4qthbtt2lfyhfo32lsw9` (`category_id`),
  CONSTRAINT `FKog2rp4qthbtt2lfyhfo32lsw9` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`),
  CONSTRAINT `products_chk_1` CHECK ((`quantity` >= 0)),
  CONSTRAINT `products_chk_2` CHECK ((`reorder_level` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'Logitech wireless mouse','Wireless Mouses',26.55,93,11,'WM-0012',2),(2,'	Test inventory product','USB-C Test Cable',9.99,107,6,'	TEST-USB-001',2),(6,'gv','wewe',0.05,165,8,'121232',2);
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchase_order_items`
--

DROP TABLE IF EXISTS `purchase_order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `purchase_order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `quantity` int NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `product_id` bigint NOT NULL,
  `purchase_order_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKs16e5vrvsp8alu0xp8m3a2ol5` (`product_id`),
  KEY `FKo3yj8ocbw2kav38548t22hgh8` (`purchase_order_id`),
  CONSTRAINT `FKo3yj8ocbw2kav38548t22hgh8` FOREIGN KEY (`purchase_order_id`) REFERENCES `purchase_orders` (`id`),
  CONSTRAINT `FKs16e5vrvsp8alu0xp8m3a2ol5` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `purchase_order_items_chk_1` CHECK ((`quantity` >= 1))
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase_order_items`
--

LOCK TABLES `purchase_order_items` WRITE;
/*!40000 ALTER TABLE `purchase_order_items` DISABLE KEYS */;
INSERT INTO `purchase_order_items` VALUES (1,20,25.00,1,1),(2,20,25.00,1,2),(3,20,23.00,1,3),(4,20,23.00,1,4),(5,23,23.00,1,5),(6,32,32.00,2,5),(7,111,23.00,1,5),(8,23,43.00,1,6),(9,13,43.00,1,6),(10,23,32.00,2,7),(11,32,31.76,2,7),(12,23,22.80,1,8),(13,10,20.00,2,9),(14,1,0.54,1,10),(15,9,9.00,2,10),(16,67,89.00,1,11),(17,78,89.00,2,11),(18,23,32.00,2,12),(19,32,33.80,2,12),(20,1,0.01,2,13);
/*!40000 ALTER TABLE `purchase_order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchase_orders`
--

DROP TABLE IF EXISTS `purchase_orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `purchase_orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_date` datetime(6) NOT NULL,
  `status` enum('CANCELLED','PENDING','RECEIVED') NOT NULL,
  `supplier_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKrpdasmb8y8xs5tiy4369xpinq` (`supplier_id`),
  CONSTRAINT `FKrpdasmb8y8xs5tiy4369xpinq` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase_orders`
--

LOCK TABLES `purchase_orders` WRITE;
/*!40000 ALTER TABLE `purchase_orders` DISABLE KEYS */;
INSERT INTO `purchase_orders` VALUES (1,'2026-11-21 12:54:12.330633','RECEIVED',2),(2,'2026-11-21 13:05:02.777056','RECEIVED',2),(3,'2026-11-21 13:06:09.752418','RECEIVED',2),(4,'2026-11-21 13:12:09.853450','CANCELLED',2),(5,'2026-11-21 13:15:34.623111','CANCELLED',2),(6,'2026-11-21 13:23:20.158897','CANCELLED',2),(7,'2026-11-22 11:07:13.800386','CANCELLED',2),(8,'2026-11-22 11:10:01.795062','CANCELLED',2),(9,'2026-11-22 11:44:43.328788','RECEIVED',2),(10,'2026-11-22 12:02:55.907116','RECEIVED',2),(11,'2026-11-24 11:08:09.608186','RECEIVED',2),(12,'2026-12-06 10:26:37.632620','CANCELLED',2),(13,'2026-12-06 10:30:20.493927','RECEIVED',2);
/*!40000 ALTER TABLE `purchase_orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_movements`
--

DROP TABLE IF EXISTS `stock_movements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `stock_movements` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `movement_date` datetime(6) NOT NULL,
  `quantity` int NOT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `type` enum('ADJUSTMENT','STOCK_IN','STOCK_OUT') NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity_after` int DEFAULT NULL,
  `quantity_before` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKjcaag8ogfjxpwmqypi1wfdaog` (`product_id`),
  CONSTRAINT `FKjcaag8ogfjxpwmqypi1wfdaog` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_movements`
--

LOCK TABLES `stock_movements` WRITE;
/*!40000 ALTER TABLE `stock_movements` DISABLE KEYS */;
INSERT INTO `stock_movements` VALUES (1,'2026-11-20 16:52:25.339243',20,'new delivery','STOCK_IN',1,NULL,NULL),(2,'2026-11-20 16:52:58.606201',20,'correction','STOCK_OUT',1,NULL,NULL),(3,'2026-11-20 16:55:43.023734',-5,'Physical stock count correction','ADJUSTMENT',1,NULL,NULL),(4,'2026-11-21 12:02:33.640109',30,'','STOCK_OUT',1,NULL,NULL),(5,'2026-11-21 12:03:52.208959',30,'New delivery','STOCK_IN',2,NULL,NULL),(6,'2026-11-21 13:02:27.058402',20,'Purchase Order #1 received','STOCK_IN',1,NULL,NULL),(7,'2026-11-21 13:05:12.160449',20,'Purchase Order #2 received','STOCK_IN',1,NULL,NULL),(8,'2026-11-21 13:06:14.595553',20,'Purchase Order #3 received','STOCK_IN',1,NULL,NULL),(9,'2026-11-21 13:47:50.938459',19,'jin','ADJUSTMENT',2,NULL,NULL),(10,'2026-11-22 11:17:31.457519',-5,'','ADJUSTMENT',1,NULL,NULL),(11,'2026-11-22 11:37:55.233502',10,'ll','STOCK_IN',1,25,15),(12,'2026-11-22 11:42:32.737574',10,'dv','STOCK_OUT',2,9,19),(13,'2026-11-22 11:44:47.776562',10,'Purchase Order #9 received','STOCK_IN',2,19,9),(14,'2026-11-22 12:03:08.757410',1,'Purchase Order #10 received','STOCK_IN',1,26,25),(15,'2026-11-22 12:03:08.764455',9,'Purchase Order #10 received','STOCK_IN',2,28,19),(16,'2026-11-24 11:07:10.726412',56,'ytfgybu','STOCK_IN',6,56,0),(17,'2026-11-24 11:08:23.677225',67,'Purchase Order #11 received','STOCK_IN',1,93,26),(18,'2026-11-24 11:08:23.681740',78,'Purchase Order #11 received','STOCK_IN',2,106,28),(19,'2026-12-06 10:21:56.267667',23,'ds','STOCK_IN',6,79,56),(20,'2026-12-06 10:22:57.997273',2,'2','STOCK_IN',6,81,79),(21,'2026-12-06 10:23:18.513358',2,'w','STOCK_OUT',6,79,81),(22,'2026-12-06 10:23:36.683293',-32,'we','ADJUSTMENT',6,47,79),(23,'2026-12-06 10:24:16.720789',118,'w','STOCK_IN',6,165,47),(24,'2026-12-06 10:30:35.127740',1,'Purchase Order #13 received','STOCK_IN',2,107,106);
/*!40000 ALTER TABLE `stock_movements` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `suppliers`
--

DROP TABLE IF EXISTS `suppliers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `suppliers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `contact_person` varchar(100) NOT NULL,
  `email` varchar(255) NOT NULL,
  `name` varchar(150) NOT NULL,
  `phone` varchar(30) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `suppliers`
--

LOCK TABLES `suppliers` WRITE;
/*!40000 ALTER TABLE `suppliers` DISABLE KEYS */;
INSERT INTO `suppliers` VALUES (2,'ecda','Prajwol Shrestha','prajwolshrestha456@gmail.com','Tech Supplies Ltd','08942');
/*!40000 ALTER TABLE `suppliers` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-06 12:47:05
