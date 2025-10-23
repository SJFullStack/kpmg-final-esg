/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19  Distrib 10.11.14-MariaDB, for debian-linux-gnu (aarch64)
--
-- Host: localhost    Database: esgdb
-- ------------------------------------------------------
-- Server version	10.11.14-MariaDB-ubu2204

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `code`
--

DROP TABLE IF EXISTS `code`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `code` (
  `cd_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '코드 PK',
  `cd_group` enum('COMPANY_TIER','DATA_TYPE','METRIC','STATUS','INDUSTRY') NOT NULL COMMENT '코드 그룹',
  `cd_code` int(11) NOT NULL COMMENT '그룹 내 코드 번호',
  `cd_name` varchar(255) NOT NULL COMMENT '표시명',
  PRIMARY KEY (`cd_id`),
  UNIQUE KEY `uk_code_group_code` (`cd_group`,`cd_code`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='공통 코드 마스터';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `code`
--

LOCK TABLES `code` WRITE;
/*!40000 ALTER TABLE `code` DISABLE KEYS */;
INSERT INTO `code` VALUES
(1,'COMPANY_TIER',101,'Tier1'),
(2,'COMPANY_TIER',102,'Tier2'),
(3,'COMPANY_TIER',103,'Tier3'),
(4,'INDUSTRY',201,'금융'),
(5,'INDUSTRY',202,'제조'),
(6,'INDUSTRY',203,'서비스'),
(7,'INDUSTRY',204,'건설'),
(8,'INDUSTRY',205,'기타'),
(9,'INDUSTRY',206,'IT'),
(10,'METRIC',301,'scope1'),
(11,'METRIC',302,'scope2'),
(12,'METRIC',303,'scope3'),
(13,'METRIC',304,'reduction_amount'),
(14,'METRIC',305,'offset_amount'),
(15,'METRIC',306,'net_amount'),
(16,'METRIC',307,'standard_amount'),
(17,'METRIC',308,'sales_krw_100m'),
(18,'METRIC',309,'debt_krw_100m'),
(19,'STATUS',401,'미승인'),
(20,'STATUS',402,'승인'),
(21,'STATUS',403,'반려');
/*!40000 ALTER TABLE `code` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `company`
--

DROP TABLE IF EXISTS `company`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `company` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '회사 ID',
  `name` varchar(255) NOT NULL COMMENT '회사명',
  `tier_cd_id` int(11) NOT NULL COMMENT '코드: COMPANY_TIER',
  `category_cd_id` int(11) NOT NULL COMMENT '코드: INDUSTRY',
  `email` varchar(255) NOT NULL COMMENT '회사 대표 이메일',
  `department` varchar(255) DEFAULT NULL COMMENT '부서',
  `phone` varchar(20) NOT NULL COMMENT '연락처',
  `aprv_cd` varchar(255) DEFAULT NULL COMMENT '본사 인증코드',
  `state_cd_id` int(11) NOT NULL COMMENT '코드: STATUS',
  `password` varchar(255) NOT NULL COMMENT '비밀번호 해시',
  `logo` longblob DEFAULT NULL COMMENT '회사 로고',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '등록일시',
  `updated_at` datetime DEFAULT NULL ON UPDATE current_timestamp() COMMENT '수정일시 자동갱신',
  `parent_id` int(11) DEFAULT NULL COMMENT '상위(모) 회사 ID',
  `company_code` varchar(64) DEFAULT NULL COMMENT '회사 자체 유니크 코드',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_company_company_code` (`company_code`),
  KEY `fk_company_tier` (`tier_cd_id`),
  KEY `fk_company_state` (`state_cd_id`),
  KEY `fk_company_category` (`category_cd_id`),
  KEY `fk_company_parent` (`parent_id`),
  CONSTRAINT `fk_company_category` FOREIGN KEY (`category_cd_id`) REFERENCES `code` (`cd_id`),
  CONSTRAINT `fk_company_parent` FOREIGN KEY (`parent_id`) REFERENCES `company` (`id`),
  CONSTRAINT `fk_company_state` FOREIGN KEY (`state_cd_id`) REFERENCES `code` (`cd_id`),
  CONSTRAINT `fk_company_tier` FOREIGN KEY (`tier_cd_id`) REFERENCES `code` (`cd_id`)
) ENGINE=InnoDB AUTO_INCREMENT=86 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='회사';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `company`
--

LOCK TABLES `company` WRITE;
/*!40000 ALTER TABLE `company` DISABLE KEYS */;
INSERT INTO `company` VALUES
(79,'삼성전자',1,4,'samsung@corp.com','ESG팀','02-1111-1111','SAMSUNG-KEY',20,'pw',NULL,'2025-08-22 16:06:28',NULL,NULL,'1001'),
(80,'삼성SDI',2,5,'sdi@corp.com','ESG팀','02-2222-2222','SDI-KEY',20,'pw',NULL,'2025-08-22 16:06:28',NULL,79,'1002'),
(81,'삼성디스플레이',2,4,'display@corp.com','ESG팀','02-3333-3333','DISPLAY-KEY',20,'pw',NULL,'2025-08-22 16:06:28',NULL,79,'1003'),
(82,'LG화학',2,5,'lgchem@corp.com','ESG팀','02-4444-4444','LGCHEM-KEY',20,'pw',NULL,'2025-08-22 16:06:28',NULL,79,'1004'),
(83,'코오롱인더스트리',3,6,'kolon@corp.com','ESG팀','02-5555-5555','KOLON-KEY',20,'pw',NULL,'2025-08-22 16:06:28',NULL,81,'1005'),
(84,'SKC',3,6,'skc@corp.com','ESG팀','02-6666-6666','SKC-KEY',20,'pw',NULL,'2025-08-22 16:06:28',NULL,80,'1006'),
(85,'포스코퓨처엠',3,7,'poscofm@corp.com','ESG팀','02-7777-7777','POSCOFM-KEY',20,'pw',NULL,'2025-08-22 16:06:28',NULL,82,'1007');
/*!40000 ALTER TABLE `company` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `data`
--

DROP TABLE IF EXISTS `data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '데이터 ID',
  `type_cd_id` int(11) NOT NULL COMMENT '코드: METRIC',
  `value` decimal(25,6) NOT NULL COMMENT '데이터 값',
  `year` int(11) NOT NULL COMMENT '발생 연도',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '등록일시',
  `updated_at` datetime DEFAULT NULL ON UPDATE current_timestamp() COMMENT '수정일시',
  `file_id` bigint(20) NOT NULL COMMENT '원천 파일 ID',
  PRIMARY KEY (`id`),
  KEY `fk_data_file` (`file_id`),
  KEY `fk_data_type` (`type_cd_id`),
  CONSTRAINT `fk_data_file` FOREIGN KEY (`file_id`) REFERENCES `file` (`id`),
  CONSTRAINT `fk_data_type` FOREIGN KEY (`type_cd_id`) REFERENCES `code` (`cd_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2077 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='업로드 데이터값';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `data`
--

LOCK TABLES `data` WRITE;
/*!40000 ALTER TABLE `data` DISABLE KEYS */;
INSERT INTO `data` VALUES
(2056,10,15000.500000,2024,'2025-08-22 16:06:28',NULL,1),
(2057,11,22000.800000,2024,'2025-08-22 16:06:28',NULL,1),
(2058,12,35000.200000,2024,'2025-08-22 16:06:28',NULL,1),
(2059,10,10000.300000,2024,'2025-08-22 16:06:28',NULL,2),
(2060,11,18000.100000,2024,'2025-08-22 16:06:28',NULL,2),
(2061,12,28000.700000,2024,'2025-08-22 16:06:28',NULL,2),
(2062,10,8000.700000,2024,'2025-08-22 16:06:28',NULL,3),
(2063,11,12000.900000,2024,'2025-08-22 16:06:28',NULL,3),
(2064,12,20000.500000,2024,'2025-08-22 16:06:28',NULL,3),
(2065,10,12500.200000,2024,'2025-08-22 16:06:28',NULL,4),
(2066,11,20500.400000,2024,'2025-08-22 16:06:28',NULL,4),
(2067,12,32500.100000,2024,'2025-08-22 16:06:28',NULL,4),
(2068,10,5500.100000,2024,'2025-08-22 16:06:28',NULL,5),
(2069,11,9000.600000,2024,'2025-08-22 16:06:28',NULL,5),
(2070,12,15000.300000,2024,'2025-08-22 16:06:28',NULL,5),
(2071,10,7200.400000,2024,'2025-08-22 16:06:28',NULL,6),
(2072,11,11500.800000,2024,'2025-08-22 16:06:28',NULL,6),
(2073,12,18500.200000,2024,'2025-08-22 16:06:28',NULL,6),
(2074,10,6800.900000,2024,'2025-08-22 16:06:28',NULL,7),
(2075,11,10200.700000,2024,'2025-08-22 16:06:28',NULL,7),
(2076,12,16500.400000,2024,'2025-08-22 16:06:28',NULL,7);
/*!40000 ALTER TABLE `data` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `file`
--

DROP TABLE IF EXISTS `file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `file` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '파일 ID',
  `name` varchar(255) NOT NULL COMMENT '파일명',
  `mime_type` varchar(255) DEFAULT NULL COMMENT 'MIME 타입',
  `extension` varchar(10) DEFAULT NULL COMMENT '확장자',
  `size` bigint(20) NOT NULL COMMENT '파일 크기',
  `checksum` varchar(64) NOT NULL COMMENT '내용 해시',
  `content` mediumblob DEFAULT NULL COMMENT '파일 바이너리',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '업로드일시',
  `updated_at` datetime DEFAULT NULL ON UPDATE current_timestamp() COMMENT '수정일시',
  `company_id` int(11) NOT NULL COMMENT '소유 회사 ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_company_checksum` (`company_id`,`checksum`),
  CONSTRAINT `fk_file_company` FOREIGN KEY (`company_id`) REFERENCES `company` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='업로드 파일';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `file`
--

LOCK TABLES `file` WRITE;
/*!40000 ALTER TABLE `file` DISABLE KEYS */;
INSERT INTO `file` VALUES
(1,'samsung_2024.csv',NULL,'csv',1000,'a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2','company_code,company_name,tier,scope1,scope2,scope3,reduction_amount,offset_amount,net_amount,standard_amount,sales_krw_100m,debt_krw_100m\r\nK001,삼성전자,1,15000.5,22000.8,35000.2,1000,500,34500.2,3000,70000,15000','2025-08-22 16:06:28',NULL,79),
(2,'sdi_2024.csv',NULL,'csv',1001,'b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3','company_code,company_name,tier,scope1,scope2,scope3,reduction_amount,offset_amount,net_amount,standard_amount,sales_krw_100m,debt_krw_100m\r\nK002,삼성SDI,2,10000.3,18000.1,28000.7,800,400,27600.7,2500,55000,12000','2025-08-22 16:06:28',NULL,80),
(3,'display_2024.csv',NULL,'csv',1002,'c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4','company_code,company_name,tier,scope1,scope2,scope3,reduction_amount,offset_amount,net_amount,standard_amount,sales_krw_100m,debt_krw_100m\r\nK003,삼성디스플레이,2,8000.7,12000.9,20000.5,700,350,19650.5,2200,50000,10000','2025-08-22 16:06:28',NULL,81),
(4,'lgchem_2024.csv',NULL,'csv',1003,'d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5','company_code,company_name,tier,scope1,scope2,scope3,reduction_amount,offset_amount,net_amount,standard_amount,sales_krw_100m,debt_krw_100m\r\nK004,LG화학,2,12500.2,20500.4,32500.1,900,450,32050.1,2800,65000,14000','2025-08-22 16:06:28',NULL,82),
(5,'kolon_2024.csv',NULL,'csv',1004,'e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6','company_code,company_name,tier,scope1,scope2,scope3,reduction_amount,offset_amount,net_amount,standard_amount,sales_krw_100m,debt_krw_100m\r\nK005,코오롱인더스트리,3,5500.1,9000.6,15000.3,500,250,14750.3,1500,30000,7000','2025-08-22 16:06:28',NULL,83),
(6,'skc_2024.csv',NULL,'csv',1005,'f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1','company_code,company_name,tier,scope1,scope2,scope3,reduction_amount,offset_amount,net_amount,standard_amount,sales_krw_100m,debt_krw_100m\r\nK006,SKC,3,7200.4,11500.8,18500.2,600,300,18200.2,1800,35000,8500','2025-08-22 16:06:28',NULL,84),
(7,'poscofm_2024.csv',NULL,'csv',1006,'g7b8c9d0e1f2g7b8c9d0e1f2g7b8c9d0e1f2g7b8c9d0e1f2g7b8c9d0e1f2g7b8','company_code,company_name,tier,scope1,scope2,scope3,reduction_amount,offset_amount,net_amount,standard_amount,sales_krw_100m,debt_krw_100m\r\nK007,포스코퓨처엠,3,6800.9,10200.7,16500.4,550,275,16225.4,1700,33000,8000','2025-08-22 16:06:28',NULL,85);
/*!40000 ALTER TABLE `file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prediction`
--

DROP TABLE IF EXISTS `prediction`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `prediction` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '예측값 ID',
  `company_id` int(11) NOT NULL COMMENT '회사 ID',
  `pred_scope1` decimal(25,6) DEFAULT NULL COMMENT '예측 Scope1',
  `pred_scope2` decimal(25,6) DEFAULT NULL COMMENT '예측 Scope2',
  `pred_scope3` decimal(25,6) DEFAULT NULL COMMENT '예측 Scope3',
  `horizon` enum('D','M','Q','Y') NOT NULL COMMENT '예측 시간단위',
  `pred_date` datetime NOT NULL COMMENT '예측 기준 시각',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '기록 생성 시각',
  PRIMARY KEY (`id`),
  KEY `fk_prediction_company` (`company_id`),
  CONSTRAINT `fk_prediction_company` FOREIGN KEY (`company_id`) REFERENCES `company` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=236 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='지표별(SCOPE1/2/3) 예측 결과';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prediction`
--

LOCK TABLES `prediction` WRITE;
/*!40000 ALTER TABLE `prediction` DISABLE KEYS */;
INSERT INTO `prediction` VALUES
(229,79,16000.000000,23000.000000,36000.000000,'Y','2025-08-22 16:06:28','2025-08-22 16:06:28'),
(230,80,11000.000000,19000.000000,29000.000000,'Y','2025-08-22 16:06:28','2025-08-22 16:06:28'),
(231,81,8500.000000,13000.000000,21000.000000,'Y','2025-08-22 16:06:28','2025-08-22 16:06:28'),
(232,82,13000.000000,21000.000000,33000.000000,'Y','2025-08-22 16:06:28','2025-08-22 16:06:28'),
(233,83,6000.000000,9500.000000,16000.000000,'Y','2025-08-22 16:06:28','2025-08-22 16:06:28'),
(234,84,7500.000000,12000.000000,19000.000000,'Y','2025-08-22 16:06:28','2025-08-22 16:06:28'),
(235,85,7000.000000,11000.000000,17000.000000,'Y','2025-08-22 16:06:28','2025-08-22 16:06:28');
/*!40000 ALTER TABLE `prediction` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'esgdb'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-08-22 16:49:24
