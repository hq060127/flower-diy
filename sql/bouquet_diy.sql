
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

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `bouquet_diy` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `bouquet_diy`;
DROP TABLE IF EXISTS `bouquet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bouquet` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cover_image` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `name` varchar(80) COLLATE utf8mb4_general_ci NOT NULL,
  `remark` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `total_price` decimal(10,2) NOT NULL,
  `total_stems` int NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `owner_id` bigint NOT NULL,
  `wrapping_id` bigint DEFAULT NULL,
  `card_code` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `card_name` varchar(60) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `card_price` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK3gt9oof78fy1okt13mym6hfuk` (`owner_id`),
  KEY `FKonoyp6q204t3i2p67qtnmetbq` (`wrapping_id`),
  CONSTRAINT `FK3gt9oof78fy1okt13mym6hfuk` FOREIGN KEY (`owner_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `FKonoyp6q204t3i2p67qtnmetbq` FOREIGN KEY (`wrapping_id`) REFERENCES `wrapping` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `bouquet` WRITE;
/*!40000 ALTER TABLE `bouquet` DISABLE KEYS */;
INSERT INTO `bouquet` VALUES (1,'/images/flowers/rose-red-close.jpg','2026-11-17 14:29:28.120710','温柔告白','送给喜欢的人，希望她喜欢','ORDERED',156.00,17,'2026-11-17 14:29:28.213971',2,1,'romantic','粉调花语卡',8.00),(2,'/images/flowers/sunflower-yellow-close.jpg','2026-11-17 14:29:28.166568','元气夏日','生日惊喜','DRAFT',95.00,8,'2026-11-17 14:29:28.168585',2,9,'kraft','牛皮手写卡',5.00);
/*!40000 ALTER TABLE `bouquet` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `bouquet_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bouquet_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `quantity` int NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `bouquet_id` bigint NOT NULL,
  `flower_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKlnq0s6pc6ohgt186d2uena54u` (`bouquet_id`),
  KEY `FKt7mwbw0ik82tqa2mrf4200772` (`flower_id`),
  CONSTRAINT `FKlnq0s6pc6ohgt186d2uena54u` FOREIGN KEY (`bouquet_id`) REFERENCES `bouquet` (`id`),
  CONSTRAINT `FKt7mwbw0ik82tqa2mrf4200772` FOREIGN KEY (`flower_id`) REFERENCES `flower` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `bouquet_item` WRITE;
/*!40000 ALTER TABLE `bouquet_item` DISABLE KEYS */;
INSERT INTO `bouquet_item` VALUES (1,6,12.00,1,1),(2,8,5.00,1,17),(3,3,6.00,1,18),(4,3,8.00,2,13),(5,5,9.00,2,7);
/*!40000 ALTER TABLE `bouquet_item` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `cart_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `quantity` int NOT NULL,
  `bouquet_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKh91wra4qn8cg4ww2bx1quon73` (`bouquet_id`),
  KEY `FKt0aaplm8banapbyp43d579ui2` (`user_id`),
  CONSTRAINT `FKh91wra4qn8cg4ww2bx1quon73` FOREIGN KEY (`bouquet_id`) REFERENCES `bouquet` (`id`),
  CONSTRAINT `FKt0aaplm8banapbyp43d579ui2` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `cart_item` WRITE;
/*!40000 ALTER TABLE `cart_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart_item` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `flower`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flower` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `category` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `close_image_url` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `color` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `image_url` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `meaning` varchar(60) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `name` varchar(60) COLLATE utf8mb4_general_ci NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `stock` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `flower` WRITE;
/*!40000 ALTER TABLE `flower` DISABLE KEYS */;
INSERT INTO `flower` VALUES (1,_binary '','玫瑰','/images/flowers/rose-red-close.jpg','正红','2026-11-17 14:29:27.686329','经典红玫瑰，花型饱满，适合表白与纪念日。','/images/flowers/rose-red.jpg','热烈而真挚的爱','红玫瑰',12.00,200),(2,_binary '','玫瑰','/images/flowers/rose-pink-close.jpg','粉色','2026-11-17 14:29:27.698423','柔和的粉玫瑰，气质甜美，送朋友与恋人都合适。','/images/flowers/rose-pink.jpg','初恋与温柔的告白','粉玫瑰',11.00,180),(3,_binary '','玫瑰','/images/flowers/rose-white-close.jpg','纯白','2026-11-17 14:29:27.705760','白玫瑰干净素雅，常用于婚礼与正式场合。','/images/flowers/rose-white.jpg','纯洁与尊敬','白玫瑰',12.00,160),(4,_binary '','玫瑰','/images/flowers/rose-champagne-close.jpg','香槟','2026-11-17 14:29:27.711282','香槟色高级耐看，是最受欢迎的玫瑰之一。','/images/flowers/rose-champagne.jpg','只钟情于你','香槟玫瑰',13.00,150),(5,_binary '','玫瑰','/images/flowers/rose-blue-close.jpg','冰蓝','2026-11-17 14:29:27.721713','染色碎冰蓝玫瑰，冷调高级，适合个性搭配。','/images/flowers/rose-blue.jpg','奇迹与相遇','碎冰蓝玫瑰',16.00,90),(6,_binary '','玫瑰','/images/flowers/preserved-rose-close.jpg','复古红','2026-11-17 14:29:27.729241','经特殊工艺处理的永生花，可长期保存。','/images/flowers/preserved-rose.jpg','永不凋零的爱','永生玫瑰',25.00,60),(7,_binary '','郁金香','/images/flowers/tulip-orange-close.jpg','橘橙','2026-11-17 14:29:27.736380','明快的橙色郁金香，春日氛围感十足。','/images/flowers/tulip-orange.jpg','温暖与热爱','橙色郁金香',9.00,140),(8,_binary '','郁金香','/images/flowers/tulip-champagne-close.jpg','香槟','2026-11-17 14:29:27.743034','花苞挺立，色调柔和，适合简约风格。','/images/flowers/tulip-champagne.jpg','优雅的祝福','香槟郁金香',9.00,140),(9,_binary '','百合','/images/flowers/lily-pink-close.jpg','粉色','2026-11-17 14:29:27.750037','带香气的粉百合，花头大，适合做主花。','/images/flowers/lily-pink.jpg','百年好合','粉百合',10.00,120),(10,_binary '','百合','/images/flowers/lily-white-close.jpg','白色','2026-11-17 14:29:27.756136','经典白百合，清新雅致。','/images/flowers/lily-white.jpg','纯洁与庄严','白百合',10.00,120),(11,_binary '','康乃馨','/images/flowers/carnation-red-close.jpg','红色','2026-11-17 14:29:27.762640','母亲节与教师节的热门花材。','/images/flowers/carnation-red.jpg','感恩与母爱','红康乃馨',7.00,200),(12,_binary '','康乃馨','/images/flowers/carnation-pink-close.jpg','粉色','2026-11-17 14:29:27.771732','粉色康乃馨层次丰富，性价比高。','/images/flowers/carnation-pink.jpg','温柔的祝福','粉康乃馨',7.00,200),(13,_binary '','向日葵','/images/flowers/sunflower-yellow-close.jpg','明黄','2026-11-17 14:29:27.777926','花朵大而明亮，给人满满元气。','/images/flowers/sunflower-yellow.jpg','向阳而生','向日葵',8.00,100),(14,_binary '','绣球','/images/flowers/hydrangea-blue-close.jpg','雾蓝','2026-11-17 14:29:27.786147','花球饱满，单支就能撑起整个造型。','/images/flowers/hydrangea-blue.jpg','团圆与美满','蓝绣球',15.00,80),(15,_binary '','绣球','/images/flowers/hydrangea-pink-close.jpg','浅粉','2026-11-17 14:29:27.793731','柔粉绣球，浪漫氛围感担当。','/images/flowers/hydrangea-pink.jpg','浪漫的期许','粉绣球',15.00,80),(16,_binary '','洋桔梗','/images/flowers/eustoma-purple-close.jpg','紫色','2026-11-17 14:29:27.800816','花瓣层层叠叠，比玫瑰更显温柔。','/images/flowers/eustoma-purple.jpg','真诚不变的爱','紫洋桔梗',9.00,150),(17,_binary '','配花','/images/flowers/gypsophila-white-close.jpg','纯白','2026-11-17 14:29:27.807921','百搭配花，能明显增加花束的蓬松度。','/images/flowers/gypsophila-white.jpg','守望与思念','满天星',5.00,300),(18,_binary '','叶材','/images/flowers/eucalyptus-green-close.jpg','灰绿','2026-11-17 14:29:27.814954','带独特清香的叶材，是韩式花束的标配。','/images/flowers/eucalyptus-green.jpg','治愈与守护','尤加利叶',6.00,250);
/*!40000 ALTER TABLE `flower` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `accent_color` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `bouquet_id` bigint DEFAULT NULL,
  `bouquet_name` varchar(80) COLLATE utf8mb4_general_ci NOT NULL,
  `composition` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `cover_image` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `quantity` int NOT NULL,
  `ribbon_color` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `stems_spec` varchar(2000) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `wrap_color` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `wrapping_name` varchar(60) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `order_id` bigint NOT NULL,
  `card_code` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `card_name` varchar(60) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `card_price` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKt4dc2r9nbvbujrljv3e23iibt` (`order_id`),
  CONSTRAINT `FKt4dc2r9nbvbujrljv3e23iibt` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `order_item` WRITE;
/*!40000 ALTER TABLE `order_item` DISABLE KEYS */;
INSERT INTO `order_item` VALUES (1,'#C9A87C',1,'温柔告白','红玫瑰 × 6、满天星 × 8、尤加利叶 × 3','/images/flowers/rose-red-close.jpg',1,'#8B5E3C','/images/flowers/rose-red-close.jpg|正红,/images/flowers/rose-red-close.jpg|正红,/images/flowers/rose-red-close.jpg|正红,/images/flowers/rose-red-close.jpg|正红,/images/flowers/rose-red-close.jpg|正红,/images/flowers/rose-red-close.jpg|正红,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/gypsophila-white-close.jpg|纯白,/images/flowers/eucalyptus-green-close.jpg|灰绿,/images/flowers/eucalyptus-green-close.jpg|灰绿,/images/flowers/eucalyptus-green-close.jpg|灰绿',156.00,'#E3C6A0','经典牛皮纸袋',1,'romantic','粉调花语卡',8.00);
/*!40000 ALTER TABLE `order_item` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(200) COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `note` varchar(300) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `order_no` varchar(40) COLLATE utf8mb4_general_ci NOT NULL,
  `phone` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `receiver` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `total_amount` decimal(10,2) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKg8pohnngqi5x1nask7nff2u7w` (`order_no`),
  KEY `FKa6ffsu1w47sjotgectd8wkcw6` (`user_id`),
  CONSTRAINT `FKa6ffsu1w47sjotgectd8wkcw6` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'上海市徐汇区漕溪北路 100 号 3 号楼 502','2026-11-17 14:29:28.198811','请用顺丰发货，谢谢','FD20261117142928671','13800138000','张小雨','MAKING',156.00,2);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `password` varchar(128) COLLATE utf8mb4_general_ci NOT NULL,
  `phone` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `real_name` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `role` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK51bvuyvihefoh4kp5syh2jpi4` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'花语工坊旗舰店','2026-11-17 14:29:27.587734','ecec360ab3fbcf82ca8ee0618abdf9ee2ced0333e7f9df57121952da8171ece7','13900001111','花店主理人','ADMIN','admin'),(2,'上海市徐汇区漕溪北路 100 号 3 号楼 502','2026-11-17 14:29:27.668894','b8484de0d088d37bff370c057782831c33875de2759c26b4a1885e6ea118da7e','13800138000','张小雨','CUSTOMER','user'),(3,'','2026-11-17 15:06:03.243795','65bad5f7dcb341f0ed3111126197df44335348434eea26b39d0f17dff33eea28','13769860683','何女士','CUSTOMER','heqi');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `wrapping`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wrapping` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `accent_color` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `active` bit(1) NOT NULL,
  `color` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `description` varchar(300) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `name` varchar(60) COLLATE utf8mb4_general_ci NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `ribbon_color` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `style` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `wrap_color` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `wrapping` WRITE;
/*!40000 ALTER TABLE `wrapping` DISABLE KEYS */;
INSERT INTO `wrapping` VALUES (1,'#C9A87C',_binary '','原木色','质朴自然的牛皮纸，适合田园风与森系花束。','经典牛皮纸袋',18.00,'#8B5E3C','牛皮纸','#E3C6A0'),(2,'#9FB0C6',_binary '','雾霾蓝','雾面质感自带柔光，冷色调搭配更高级。','雾面柔光纸',20.00,'#64748B','雾面纸','#CBD5E1'),(3,'#E4DACB',_binary '','米白','轻盈的白色网纱，营造韩剧同款氛围。','韩式白纱网',25.00,'#D9B8A6','网纱','#F5F1EA'),(4,'#EFB9C3',_binary '','浅粉','少女感满满的粉色手提袋，送礼更方便。','樱花粉手提袋',22.00,'#C98A9A','手提袋','#F8D7DC'),(5,'#D8C9AC',_binary '','米黄','复古英文报纸纹理，文艺气息十足。','复古报纸袋',19.00,'#7A6A52','报纸纸','#EFE6D2'),(6,'#1E3A31',_binary '','墨绿','丝绒质感礼盒，适合纪念日等重要场合。','墨绿丝绒礼盒',35.00,'#C8B27F','礼盒','#2F4F43'),(7,'#D2B77E',_binary '','香槟金','缎面光泽柔和，整体气质优雅。','香槟金缎面袋',28.00,'#9C7B45','缎面','#E8D3A9'),(8,'#C8DCE3',_binary '','透明','透明果冻袋可完整展示花束，年轻感强。','透明果冻手提袋',23.00,'#E7A0B0','手提袋','#EAF2F5'),(9,'#DE8F52',_binary '','落日橘','温暖橘色格纹，适合向日葵等暖色花材。','落日橘格纹袋',21.00,'#B4573A','格纹纸','#F3B27A'),(10,'#5E1F2B',_binary '','酒红','酒红配金色丝带，浪漫又浓烈。','勃艮第酒红袋',26.00,'#D4AF7A','雾面纸','#7B2D3B');
/*!40000 ALTER TABLE `wrapping` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

