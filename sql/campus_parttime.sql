-- MySQL dump 10.13  Distrib 8.0.33, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: campus_parttime
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Current Database: `campus_parttime`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `campus_parttime` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `campus_parttime`;

--
-- Table structure for table `ai_audit_log`
--

DROP TABLE IF EXISTS `ai_audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ai_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `credit_code` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `job_desc` text COLLATE utf8mb4_unicode_ci,
  `result_json` text COLLATE utf8mb4_unicode_ci COMMENT 'AIè¿”å›žåŽŸå§‹JSONç»“æžœ',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_audit_log`
--

LOCK TABLES `ai_audit_log` WRITE;
/*!40000 ALTER TABLE `ai_audit_log` DISABLE KEYS */;
INSERT INTO `ai_audit_log` (`id`, `company_name`, `credit_code`, `job_desc`, `result_json`, `create_time`) VALUES (1,'肯德基校园店','91110108MA01XXXX','前台服务员 18元/小时','{\"enterpriseStatus\":\"存续\",\"safetyScore\":92,\"riskLevel\":\"低风险\",\"riskDescription\":\"\",\"suggestion\":\"该企业资质正常，岗位信息无明显风险，可放心报名。\"}','2026-05-30 06:17:49'),(2,'瑞幸咖啡大学城店','91350200MA34XXXX','咖啡师兼职 22元/小时','{\"enterpriseStatus\":\"存续\",\"safetyScore\":78,\"riskLevel\":\"低风险\",\"riskDescription\":\"\",\"suggestion\":\"该企业资质正常，岗位信息无明显风险，可放心报名。\"}','2026-05-30 06:17:49'),(3,'日赚千元工作室','91110108XXXXXXXX','日薪1000 保证金299','{\"enterpriseStatus\":\"存续\",\"safetyScore\":25,\"riskLevel\":\"高风险\",\"riskDescription\":\"岗位描述包含敏感词（押金/刷单/先交费等），疑似诈骗。\",\"suggestion\":\"强烈不建议报名，谨防上当受骗。如已缴费请及时报警。\"}','2026-05-30 06:17:49');
/*!40000 ALTER TABLE `ai_audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application`
--

DROP TABLE IF EXISTS `application`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `job_id` bigint NOT NULL COMMENT 'å²—ä½id',
  `student_id` bigint NOT NULL COMMENT 'å­¦ç”Ÿç”¨æˆ·id',
  `apply_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `status` tinyint DEFAULT '1' COMMENT '1å¾…ç¡®è®¤ 2å·²å½•ç”¨ 3å·²æ‹’ç» 4å·²å®Œæˆ 5è¿çº¦',
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `job_id` (`job_id`),
  KEY `student_id` (`student_id`),
  CONSTRAINT `application_ibfk_1` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`),
  CONSTRAINT `application_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application`
--

LOCK TABLES `application` WRITE;
/*!40000 ALTER TABLE `application` DISABLE KEYS */;
INSERT INTO `application` (`id`, `job_id`, `student_id`, `apply_time`, `status`, `remark`) VALUES (1,1,3,'2026-05-30 06:17:49',2,'已录用，排班周一三五'),(2,5,3,'2026-05-30 06:17:49',4,'已完成一个月'),(3,7,3,'2026-05-30 06:17:49',1,NULL),(4,1,3,'2026-05-30 06:17:49',2,'已录用，排班周二四六'),(5,3,3,'2026-05-30 06:17:49',1,'等待确认'),(6,9,3,'2026-05-30 06:17:49',4,'工作认真，已结算'),(7,2,4,'2026-05-30 06:17:49',5,'未按时到岗，标记违约'),(8,4,4,'2026-05-30 06:17:49',2,'配送中'),(9,8,4,'2026-05-30 06:17:49',1,NULL),(10,3,5,'2026-05-30 06:17:49',2,'已录用'),(11,6,5,'2026-05-30 06:17:49',4,'已完成'),(12,10,5,'2026-05-30 06:17:49',1,NULL),(13,1,6,'2026-05-30 06:17:49',3,'时间冲突，已拒绝'),(14,7,6,'2026-05-30 06:17:49',2,'家教进行中'),(15,2,7,'2026-05-30 06:17:49',5,'连续旷工2天'),(16,5,7,'2026-05-30 06:17:49',5,'未到岗'),(17,9,7,'2026-05-30 06:17:49',2,'已录用');
/*!40000 ALTER TABLE `application` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `evaluation`
--

DROP TABLE IF EXISTS `evaluation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `evaluation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `job_id` bigint NOT NULL COMMENT 'å²—ä½id',
  `student_id` bigint NOT NULL COMMENT 'å­¦ç”Ÿç”¨æˆ·id',
  `rating` int NOT NULL COMMENT 'è¯„åˆ† 1-5',
  `comment` text COLLATE utf8mb4_unicode_ci COMMENT 'è¯„ä»·å†…å®¹',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `job_id` (`job_id`),
  KEY `student_id` (`student_id`),
  CONSTRAINT `evaluation_ibfk_1` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`),
  CONSTRAINT `evaluation_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `evaluation`
--

LOCK TABLES `evaluation` WRITE;
/*!40000 ALTER TABLE `evaluation` DISABLE KEYS */;
INSERT INTO `evaluation` (`id`, `job_id`, `student_id`, `rating`, `comment`, `create_time`) VALUES (1,1,3,5,'店长人很好，排班灵活，工资按时发放。工作环境干净整洁，推荐！','2026-05-30 06:17:49'),(2,1,3,4,'整体不错，就是高峰期比较忙。建议多招几个人分担。','2026-05-30 06:17:49'),(3,2,4,3,'后厨比较累，油烟大。但工资比前台高，能接受。','2026-05-30 06:17:49'),(4,3,5,5,'学到了很多咖啡知识，培训很专业。工作氛围好，强烈推荐！','2026-05-30 06:17:49'),(5,4,4,4,'配送比较自由，午高峰有点累。建议配个好点的电动车。','2026-05-30 06:17:49'),(6,5,3,4,'分拣工作不难，就是搬快递有点重。半天120块性价比可以。','2026-05-30 06:17:49'),(7,6,5,5,'自由接单很方便，适合课少的同学。每件3块钱，一天能赚50-80。','2026-05-30 06:17:49'),(8,7,3,5,'学生很听话，家长也客气。150一次很良心的价格。','2026-05-30 06:17:49'),(9,9,3,4,'理货挺轻松的，就是站的时间长了脚疼。老板人不错。','2026-05-30 06:17:49'),(10,10,5,3,'收银台有时候排很长的队，压力有点大。不过能学到东西。','2026-05-30 06:17:49');
/*!40000 ALTER TABLE `evaluation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `job`
--

DROP TABLE IF EXISTS `job`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `business_id` bigint NOT NULL COMMENT 'å•†å®¶ç”¨æˆ·id',
  `title` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å²—ä½æ ‡é¢˜',
  `description` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å²—ä½æè¿°',
  `salary` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'è–ªèµ„è¯´æ˜Ž',
  `location` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'å·¥ä½œåœ°ç‚¹',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT 'çº¬åº¦',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT 'ç»åº¦',
  `requirements` text COLLATE utf8mb4_unicode_ci COMMENT 'ä»»èŒè¦æ±‚',
  `status` tinyint DEFAULT '1' COMMENT '1å¾…å®¡æ ¸ 2å·²é€šè¿‡ 3å·²æ‹’ç» 4å·²ä¸‹æž¶',
  `audit_remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'å®¡æ ¸å¤‡æ³¨',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `business_id` (`business_id`),
  CONSTRAINT `job_ibfk_1` FOREIGN KEY (`business_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job`
--

LOCK TABLES `job` WRITE;
/*!40000 ALTER TABLE `job` DISABLE KEYS */;
INSERT INTO `job` (`id`, `business_id`, `title`, `description`, `salary`, `location`, `latitude`, `longitude`, `requirements`, `status`, `audit_remark`, `create_time`, `update_time`) VALUES (1,7,'肯德基前台服务员','负责前台点餐收银、配餐、大厅清洁工作。工作时间灵活，可排班。','18元/小时','肯德基（大学城地铁站B口店）',23.0476200,113.3918500,'在校大学生，形象良好，有服务意识',2,'资质齐全，审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(2,7,'肯德基后厨帮工','协助后厨备料、炸鸡、包装等工作，需持有健康证。','20元/小时','肯德基（大学城地铁站B口店）',23.0476200,113.3918500,'持健康证，能接受站立工作',2,'审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(3,8,'瑞幸咖啡师（兼职）','制作咖啡饮品、收银、门店清洁。提供专业培训。','22元/小时','瑞幸咖啡（大学城商业街店）',23.0483500,113.3956800,'对咖啡有兴趣，能接受早晚班',2,'岗位合规','2026-05-30 06:17:49','2026-05-30 12:50:19'),(4,8,'瑞幸配送员','校内外卖配送，自备电动车。午高峰11:00-13:00。','25元/小时+配送提成','大学城片区（贝岗大街配送范围）',23.0492000,113.3945000,'有电动车，熟悉校园路线',2,'审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(5,9,'快递分拣员','快递分拣、扫码入库、上架。工作时间上午8-12点。','120元/半天','顺丰速运（大学城东门店）',23.0518300,113.3987200,'能吃苦耐劳，细心',2,'正常岗位','2026-05-30 06:17:49','2026-05-30 12:50:19'),(6,9,'校园快递代取','代取快递送至宿舍楼下，按件计费。自由接单。','3元/件','广州大学城全域',23.0485000,113.3938000,'自备小推车优先',2,'审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(7,10,'高中数学家教','辅导高一学生数学，每周六下午2-4点。需有教学经验。','150元/次（2小时）','观澜苑小区（大学城中五路）',23.0452800,113.3975600,'数学专业优先，有家教经验',2,'审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(8,10,'英语口语陪练','与初中生进行英语口语对话练习，纠正发音。每周2次。','80元/小时','广州大学城图书馆',23.0461500,113.3928000,'英语六级550+或专八',2,'审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(9,11,'超市理货员','商品上架、整理货架、盘点库存。','16元/小时','校园优选超市（大学城生活区一楼）',23.0443200,113.3906500,'细心负责',2,'审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(10,11,'超市收银员','收银结账、处理退换货。需简单培训。','17元/小时','校园优选超市（大学城生活区一楼）',23.0443200,113.3906500,'会基本电脑操作',2,'审核通过','2026-05-30 06:17:49','2026-05-30 12:50:19'),(11,7,'肯德基夜班清洁','夜间22:00-02:00门店深度清洁。','25元/小时','肯德基（大学城地铁站B口店）',23.0476200,113.3918500,'能接受夜班',1,NULL,'2026-05-30 06:17:49','2026-05-30 12:50:19'),(12,8,'新品推广员','在校内推广瑞幸新品，发放试饮。','100元/天+提成','广州大学第二饭堂门口',23.0469800,113.3951200,'外向开朗',1,NULL,'2026-05-30 06:17:49','2026-05-30 12:50:19'),(13,13,'日薪1000轻松兼职','无需经验日薪1000，只需缴纳299元保证金即可上岗，保证月入过万！','1000元/日','线上',NULL,NULL,'无门槛',3,'包含押金/保证金等敏感词，疑似诈骗，不予通过','2026-05-30 06:17:49','2026-05-30 06:40:04'),(14,13,'刷单兼职','手机刷单，每单5-20元，日结。先交99元入会费。','5-20元/单','线上',NULL,NULL,'无',3,'刷单类岗位，涉嫌违法，不予通过','2026-05-30 06:17:49','2026-05-30 06:49:28');
/*!40000 ALTER TABLE `job` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç™»å½•è´¦å·',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'BCrypt åŠ å¯†å¯†ç ',
  `role` enum('student','business','admin') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'student',
  `real_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'çœŸå®žå§“å',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` tinyint DEFAULT '1' COMMENT '1å¯ç”¨ 0ç¦ç”¨',
  `approve_status` tinyint DEFAULT '1' COMMENT 'å•†å®¶ä¸“ç”¨: 1å¾…å®¡æ ¸ 2é€šè¿‡ 3æ‹’ç»',
  `break_count` int DEFAULT '0' COMMENT 'è¿çº¦æ¬¡æ•°',
  `blacklist_end_time` datetime DEFAULT NULL COMMENT 'æ‹‰é»‘æˆªæ­¢æ—¶é—´',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` (`id`, `username`, `password`, `role`, `real_name`, `phone`, `email`, `status`, `approve_status`, `break_count`, `blacklist_end_time`, `create_time`, `update_time`) VALUES (1,'admin','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','admin','系统管理员','13800000000','admin@campus.com',1,1,0,NULL,'2026-05-30 06:00:47','2026-05-30 06:39:30'),(3,'zhangsan','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','student','张三','13900001111','zhangsan@stu.edu.cn',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(4,'lisi','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','student','李四','13900002222','lisi@stu.edu.cn',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(5,'wangwu','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','student','王五','13900003333','wangwu@stu.edu.cn',1,2,1,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(6,'zhaoliu','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','student','赵六','13900004444','zhaoliu@stu.edu.cn',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(7,'sunqi','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','student','孙七','13900005555','sunqi@stu.edu.cn',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(8,'zhouba','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','student','周八','13900006666','zhouba@stu.edu.cn',1,2,2,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(9,'kfc_campus','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','business','肯德基校园店','15800001111','kfc@store.com',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(10,'luckin_coffee','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','business','瑞幸咖啡大学城店','15800002222','luckin@store.com',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(11,'sf_express','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','business','顺丰速运校园站','15800003333','sf@express.com',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(12,'tutor_home','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','business','学而思家教中心','15800004444','tutor@edu.com',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(13,'campus_shop','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','business','校园优选超市','15800005555','shop@campus.com',1,2,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(14,'new_biz','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','business','新兴教育科技','15800006666','new@biz.com',1,1,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30'),(15,'shady_co','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','business','日赚千元工作室','15800007777','shady@co.com',1,3,0,NULL,'2026-05-30 06:17:49','2026-05-30 06:39:30');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'campus_parttime'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-31 11:45:02
