-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: 10.7.80.127    Database: ruoyi-ai
-- ------------------------------------------------------
-- Server version	8.0.43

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
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_menu` (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) DEFAULT NULL COMMENT '路由参数',
  `route_name` varchar(50) DEFAULT '' COMMENT '路由名称',
  `is_frame` int DEFAULT '1' COMMENT '是否为外链（0是 1否）',
  `is_cache` int DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) DEFAULT '#' COMMENT '菜单图标',
  `create_by` bigint DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `query_param` varchar(255) DEFAULT NULL COMMENT '路由参数',
  `create_dept` bigint DEFAULT NULL COMMENT '创建部门',
  `tenant_id` bigint DEFAULT NULL,
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2075463054871052290 DEFAULT CHARSET=utf8mb3 COMMENT='菜单权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_menu`
--

LOCK TABLES `sys_menu` WRITE;
/*!40000 ALTER TABLE `sys_menu` DISABLE KEYS */;
INSERT INTO `sys_menu` VALUES (1,'系统管理',0,1,'system',NULL,'','',1,0,'M','0','0','','system',NULL,'2026-06-25 11:09:39',NULL,NULL,'系统管理目录',NULL,NULL,NULL),(2,'系统监控',0,2,'monitor',NULL,'','',1,0,'M','0','0','','monitor',NULL,'2026-06-25 11:09:39',NULL,NULL,'系统监控目录',NULL,NULL,NULL),(3,'系统工具',0,3,'tool',NULL,'','',1,0,'M','0','0','','tool',NULL,'2026-06-25 11:09:39',NULL,NULL,'系统工具目录',NULL,NULL,NULL),(4,'若依官网',0,4,'http://ruoyi.vip',NULL,'','',0,0,'M','0','0','','guide',NULL,'2026-06-25 11:09:39',NULL,NULL,'若依官网地址',NULL,NULL,NULL),(100,'用户管理',1,1,'user','system/user/index','','',1,0,'C','0','0','system:user:list','user',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(101,'角色管理',1,2,'role','system/role/index','','',1,0,'C','0','0','system:role:list','peoples',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(102,'菜单管理',1,3,'menu','system/menu/index','','',1,0,'C','0','0','system:menu:list','tree-table',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(103,'部门管理',1,4,'dept','system/dept/index','','',1,0,'C','0','0','system:dept:list','tree',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(104,'岗位管理',1,5,'post','system/post/index','','',1,0,'C','0','0','system:post:list','post',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(105,'字典管理',1,6,'dict','system/dict/index','','',1,0,'C','0','0','system:dict:list','dict',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(106,'参数设置',1,7,'config','system/config/index','','',1,0,'C','0','0','system:config:list','edit',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(107,'通知公告',1,8,'notice','system/notice/index','','',1,0,'C','0','0','system:notice:list','message',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(108,'日志管理',1,9,'log','','','',1,0,'M','0','0','','log',NULL,'2026-06-25 11:09:39',NULL,NULL,'日志管理菜单',NULL,NULL,NULL),(109,'在线用户',2,1,'online','monitor/online/index','','',1,0,'C','0','0','monitor:online:list','online',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(110,'定时任务',2,2,'job','monitor/job/index','','',1,0,'C','0','0','monitor:job:list','job',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(111,'数据监控',2,3,'druid','monitor/druid/index','','',1,0,'C','0','0','monitor:druid:list','druid',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(112,'服务监控',2,4,'server','monitor/server/index','','',1,0,'C','0','0','monitor:server:list','server',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(113,'缓存监控',2,5,'cache','monitor/cache/index','','',1,0,'C','0','0','monitor:cache:list','redis',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(114,'缓存列表',2,6,'cacheList','monitor/cache/list','','',1,0,'C','0','0','monitor:cache:list','redis-list',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(115,'表单构建',3,1,'build','tool/build/index','','',1,0,'C','0','0','tool:build:list','build',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(116,'代码生成',3,2,'gen','tool/gen/index','','',1,0,'C','0','0','tool:gen:list','code',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(117,'系统接口',3,3,'swagger','tool/swagger/index','','',1,0,'C','0','0','tool:swagger:list','swagger',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(500,'操作日志',108,1,'operlog','monitor/operlog/index','','',1,0,'C','0','0','monitor:operlog:list','form',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(501,'登录日志',108,2,'logininfor','monitor/logininfor/index','','',1,0,'C','0','0','monitor:logininfor:list','logininfor',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(1000,'用户查询',100,1,'','','','',1,0,'F','0','0','system:user:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1001,'用户新增',100,2,'','','','',1,0,'F','0','0','system:user:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1002,'用户修改',100,3,'','','','',1,0,'F','0','0','system:user:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1003,'用户删除',100,4,'','','','',1,0,'F','0','0','system:user:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1004,'用户导出',100,5,'','','','',1,0,'F','0','0','system:user:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1005,'用户导入',100,6,'','','','',1,0,'F','0','0','system:user:import','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1006,'重置密码',100,7,'','','','',1,0,'F','0','0','system:user:resetPwd','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1007,'角色查询',101,1,'','','','',1,0,'F','0','0','system:role:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1008,'角色新增',101,2,'','','','',1,0,'F','0','0','system:role:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1009,'角色修改',101,3,'','','','',1,0,'F','0','0','system:role:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1010,'角色删除',101,4,'','','','',1,0,'F','0','0','system:role:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1011,'角色导出',101,5,'','','','',1,0,'F','0','0','system:role:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1012,'菜单查询',102,1,'','','','',1,0,'F','0','0','system:menu:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1013,'菜单新增',102,2,'','','','',1,0,'F','0','0','system:menu:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1014,'菜单修改',102,3,'','','','',1,0,'F','0','0','system:menu:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1015,'菜单删除',102,4,'','','','',1,0,'F','0','0','system:menu:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1016,'部门查询',103,1,'','','','',1,0,'F','0','0','system:dept:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1017,'部门新增',103,2,'','','','',1,0,'F','0','0','system:dept:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1018,'部门修改',103,3,'','','','',1,0,'F','0','0','system:dept:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1019,'部门删除',103,4,'','','','',1,0,'F','0','0','system:dept:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1020,'岗位查询',104,1,'','','','',1,0,'F','0','0','system:post:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1021,'岗位新增',104,2,'','','','',1,0,'F','0','0','system:post:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1022,'岗位修改',104,3,'','','','',1,0,'F','0','0','system:post:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1023,'岗位删除',104,4,'','','','',1,0,'F','0','0','system:post:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1024,'岗位导出',104,5,'','','','',1,0,'F','0','0','system:post:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1025,'字典查询',105,1,'#','','','',1,0,'F','0','0','system:dict:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1026,'字典新增',105,2,'#','','','',1,0,'F','0','0','system:dict:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1027,'字典修改',105,3,'#','','','',1,0,'F','0','0','system:dict:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1028,'字典删除',105,4,'#','','','',1,0,'F','0','0','system:dict:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1029,'字典导出',105,5,'#','','','',1,0,'F','0','0','system:dict:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1030,'参数查询',106,1,'#','','','',1,0,'F','0','0','system:config:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1031,'参数新增',106,2,'#','','','',1,0,'F','0','0','system:config:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1032,'参数修改',106,3,'#','','','',1,0,'F','0','0','system:config:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1033,'参数删除',106,4,'#','','','',1,0,'F','0','0','system:config:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1034,'参数导出',106,5,'#','','','',1,0,'F','0','0','system:config:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1035,'公告查询',107,1,'#','','','',1,0,'F','0','0','system:notice:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1036,'公告新增',107,2,'#','','','',1,0,'F','0','0','system:notice:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1037,'公告修改',107,3,'#','','','',1,0,'F','0','0','system:notice:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1038,'公告删除',107,4,'#','','','',1,0,'F','0','0','system:notice:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1039,'操作查询',500,1,'#','','','',1,0,'F','0','0','monitor:operlog:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1040,'操作删除',500,2,'#','','','',1,0,'F','0','0','monitor:operlog:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1041,'日志导出',500,3,'#','','','',1,0,'F','0','0','monitor:operlog:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1042,'登录查询',501,1,'#','','','',1,0,'F','0','0','monitor:logininfor:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1043,'登录删除',501,2,'#','','','',1,0,'F','0','0','monitor:logininfor:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1044,'日志导出',501,3,'#','','','',1,0,'F','0','0','monitor:logininfor:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1045,'账户解锁',501,4,'#','','','',1,0,'F','0','0','monitor:logininfor:unlock','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1046,'在线查询',109,1,'#','','','',1,0,'F','0','0','monitor:online:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1047,'批量强退',109,2,'#','','','',1,0,'F','0','0','monitor:online:batchLogout','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1048,'单条强退',109,3,'#','','','',1,0,'F','0','0','monitor:online:forceLogout','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1049,'任务查询',110,1,'#','','','',1,0,'F','0','0','monitor:job:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1050,'任务新增',110,2,'#','','','',1,0,'F','0','0','monitor:job:add','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1051,'任务修改',110,3,'#','','','',1,0,'F','0','0','monitor:job:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1052,'任务删除',110,4,'#','','','',1,0,'F','0','0','monitor:job:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1053,'状态修改',110,5,'#','','','',1,0,'F','0','0','monitor:job:changeStatus','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1054,'任务导出',110,6,'#','','','',1,0,'F','0','0','monitor:job:export','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1055,'生成查询',116,1,'#','','','',1,0,'F','0','0','tool:gen:query','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1056,'生成修改',116,2,'#','','','',1,0,'F','0','0','tool:gen:edit','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1057,'生成删除',116,3,'#','','','',1,0,'F','0','0','tool:gen:remove','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1058,'导入代码',116,4,'#','','','',1,0,'F','0','0','tool:gen:import','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1059,'预览代码',116,5,'#','','','',1,0,'F','0','0','tool:gen:preview','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(1060,'生成代码',116,6,'#','','','',1,0,'F','0','0','tool:gen:code','#',NULL,'2026-06-25 11:09:39',NULL,NULL,'',NULL,NULL,NULL),(2000,'考勤记录',2073682829139914754,4,'attendance','system/attendance/index','','',1,0,'C','0','0','system:attendance:list','#',NULL,'2026-07-05 16:06:34',1,'2026-07-05 16:19:22',NULL,NULL,NULL,NULL),(2001,'考勤记录查询',2000,1,'#','',NULL,'',1,0,'F','0','0','system:attendance:query','#',NULL,'2026-06-25 11:29:20',NULL,NULL,'',NULL,NULL,NULL),(2002,'考勤记录新增',2000,2,'#','',NULL,'',1,0,'F','0','0','system:attendance:add','#',NULL,'2026-06-25 11:29:20',NULL,NULL,'',NULL,NULL,NULL),(2003,'考勤记录修改',2000,3,'#','',NULL,'',1,0,'F','0','0','system:attendance:edit','#',NULL,'2026-06-25 11:29:20',NULL,NULL,'',NULL,NULL,NULL),(2004,'考勤记录删除',2000,4,'#','',NULL,'',1,0,'F','0','0','system:attendance:remove','#',NULL,'2026-06-25 11:29:20',NULL,NULL,'',NULL,NULL,NULL),(2005,'考勤记录导出',2000,5,'#','',NULL,'',1,0,'F','0','0','system:attendance:export','#',NULL,'2026-06-25 11:29:20',NULL,NULL,'',NULL,NULL,NULL),(2006,'班级信息',2073682829139914754,5,'class','system/class/index','','',1,0,'C','0','0','system:class:list','#',NULL,'2026-07-05 16:06:34',1,'2026-07-05 16:19:34',NULL,NULL,NULL,NULL),(2007,'班级信息查询',2006,1,'#','',NULL,'',1,0,'F','0','0','system:class:query','#',NULL,'2026-06-25 11:29:34',NULL,NULL,'',NULL,NULL,NULL),(2008,'班级信息新增',2006,2,'#','',NULL,'',1,0,'F','0','0','system:class:add','#',NULL,'2026-06-25 11:29:34',NULL,NULL,'',NULL,NULL,NULL),(2009,'班级信息修改',2006,3,'#','',NULL,'',1,0,'F','0','0','system:class:edit','#',NULL,'2026-06-25 11:29:34',NULL,NULL,'',NULL,NULL,NULL),(2010,'班级信息删除',2006,4,'#','',NULL,'',1,0,'F','0','0','system:class:remove','#',NULL,'2026-06-25 11:29:34',NULL,NULL,'',NULL,NULL,NULL),(2011,'班级信息导出',2006,5,'#','',NULL,'',1,0,'F','0','0','system:class:export','#',NULL,'2026-06-25 11:29:34',NULL,NULL,'',NULL,NULL,NULL),(2012,'课程信息',2073682829139914754,6,'course','teaching/course/index','','',1,0,'C','0','0','system:course:list','#',NULL,'2026-07-05 16:06:34',1,'2026-07-05 16:19:44',NULL,NULL,NULL,NULL),(2013,'课程信息查询',2012,1,'#','',NULL,'',1,0,'F','0','0','system:course:query','#',NULL,'2026-06-25 11:29:45',NULL,NULL,'',NULL,NULL,NULL),(2014,'课程信息新增',2012,2,'#','',NULL,'',1,0,'F','0','0','system:course:add','#',NULL,'2026-06-25 11:29:45',NULL,NULL,'',NULL,NULL,NULL),(2015,'课程信息修改',2012,3,'#','',NULL,'',1,0,'F','0','0','system:course:edit','#',NULL,'2026-06-25 11:29:45',NULL,NULL,'',NULL,NULL,NULL),(2016,'课程信息删除',2012,4,'#','',NULL,'',1,0,'F','0','0','system:course:remove','#',NULL,'2026-06-25 11:29:45',NULL,NULL,'',NULL,NULL,NULL),(2017,'课程信息导出',2012,5,'#','',NULL,'',1,0,'F','0','0','system:course:export','#',NULL,'2026-06-25 11:29:45',NULL,NULL,'',NULL,NULL,NULL),(2018,'学生信息',2073682829139914754,7,'student','teaching/student/index','','',1,0,'C','0','0','system:student:list','#',NULL,'2026-07-05 16:06:34',1,'2026-07-05 16:19:50',NULL,NULL,NULL,NULL),(2019,'学生信息查询',2018,1,'#','',NULL,'',1,0,'F','0','0','system:student:query','#',NULL,'2026-06-25 11:29:55',NULL,NULL,'',NULL,NULL,NULL),(2020,'学生信息新增',2018,2,'#','',NULL,'',1,0,'F','0','0','system:student:add','#',NULL,'2026-06-25 11:29:55',NULL,NULL,'',NULL,NULL,NULL),(2021,'学生信息修改',2018,3,'#','',NULL,'',1,0,'F','0','0','system:student:edit','#',NULL,'2026-06-25 11:29:55',NULL,NULL,'',NULL,NULL,NULL),(2022,'学生信息删除',2018,4,'#','',NULL,'',1,0,'F','0','0','system:student:remove','#',NULL,'2026-06-25 11:29:55',NULL,NULL,'',NULL,NULL,NULL),(2023,'学生信息导出',2018,5,'#','',NULL,'',1,0,'F','0','0','system:student:export','#',NULL,'2026-06-25 11:29:55',NULL,NULL,'',NULL,NULL,NULL),(2024,'学生出勤记录',2073682829139914754,8,'records','system/records/index','','',1,0,'C','0','0','system:records:list','#',NULL,'2026-07-05 16:06:34',1,'2026-07-05 16:19:56',NULL,NULL,NULL,NULL),(2025,'学生出勤记录查询',2024,1,'#','',NULL,'',1,0,'F','0','0','system:records:query','#',NULL,'2026-06-25 16:34:51',NULL,NULL,'',NULL,NULL,NULL),(2026,'学生出勤记录新增',2024,2,'#','',NULL,'',1,0,'F','0','0','system:records:add','#',NULL,'2026-06-25 16:34:51',NULL,NULL,'',NULL,NULL,NULL),(2027,'学生出勤记录修改',2024,3,'#','',NULL,'',1,0,'F','0','0','system:records:edit','#',NULL,'2026-06-25 16:34:51',NULL,NULL,'',NULL,NULL,NULL),(2028,'学生出勤记录删除',2024,4,'#','',NULL,'',1,0,'F','0','0','system:records:remove','#',NULL,'2026-06-25 16:34:51',NULL,NULL,'',NULL,NULL,NULL),(2029,'学生出勤记录导出',2024,5,'#','',NULL,'',1,0,'F','0','0','system:records:export','#',NULL,'2026-06-25 16:34:51',NULL,NULL,'',NULL,NULL,NULL),(2030,'提示词模板',3,9,'prompts','operator/promptTemplate/index','','',1,0,'C','0','0','system:prompts:list','#',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(2031,'提示词模板查询',2030,1,'#','',NULL,'',1,0,'F','0','0','system:prompts:query','#',NULL,'2026-06-25 16:35:06',NULL,NULL,'',NULL,NULL,NULL),(2032,'提示词模板新增',2030,2,'#','',NULL,'',1,0,'F','0','0','system:prompts:add','#',NULL,'2026-06-25 16:35:06',NULL,NULL,'',NULL,NULL,NULL),(2033,'提示词模板修改',2030,3,'#','',NULL,'',1,0,'F','0','0','system:prompts:edit','#',NULL,'2026-06-25 16:35:06',NULL,NULL,'',NULL,NULL,NULL),(2034,'提示词模板删除',2030,4,'#','',NULL,'',1,0,'F','0','0','system:prompts:remove','#',NULL,'2026-06-25 16:35:06',NULL,NULL,'',NULL,NULL,NULL),(2035,'提示词模板导出',2030,5,'#','',NULL,'',1,0,'F','0','0','system:prompts:export','#',NULL,'2026-06-25 16:35:06',NULL,NULL,'',NULL,NULL,NULL),(2036,'AI对话会话',3,10,'conversations','system/conversations/index','','',1,0,'C','0','0','system:conversations:list','#',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(2037,'AI对话会话查询',2036,1,'#','',NULL,'',1,0,'F','0','0','system:conversations:query','#',NULL,'2026-06-25 16:35:20',NULL,NULL,'',NULL,NULL,NULL),(2038,'AI对话会话新增',2036,2,'#','',NULL,'',1,0,'F','0','0','system:conversations:add','#',NULL,'2026-06-25 16:35:20',NULL,NULL,'',NULL,NULL,NULL),(2039,'AI对话会话修改',2036,3,'#','',NULL,'',1,0,'F','0','0','system:conversations:edit','#',NULL,'2026-06-25 16:35:20',NULL,NULL,'',NULL,NULL,NULL),(2040,'AI对话会话删除',2036,4,'#','',NULL,'',1,0,'F','0','0','system:conversations:remove','#',NULL,'2026-06-25 16:35:20',NULL,NULL,'',NULL,NULL,NULL),(2041,'AI对话会话导出',2036,5,'#','',NULL,'',1,0,'F','0','0','system:conversations:export','#',NULL,'2026-06-25 16:35:20',NULL,NULL,'',NULL,NULL,NULL),(2042,'对话消息',3,11,'messages','system/messages/index','','',1,0,'C','0','0','system:messages:list','#',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(2043,'对话消息查询',2042,1,'#','',NULL,'',1,0,'F','0','0','system:messages:query','#',NULL,'2026-06-25 16:35:32',NULL,NULL,'',NULL,NULL,NULL),(2044,'对话消息新增',2042,2,'#','',NULL,'',1,0,'F','0','0','system:messages:add','#',NULL,'2026-06-25 16:35:32',NULL,NULL,'',NULL,NULL,NULL),(2045,'对话消息修改',2042,3,'#','',NULL,'',1,0,'F','0','0','system:messages:edit','#',NULL,'2026-06-25 16:35:32',NULL,NULL,'',NULL,NULL,NULL),(2046,'对话消息删除',2042,4,'#','',NULL,'',1,0,'F','0','0','system:messages:remove','#',NULL,'2026-06-25 16:35:32',NULL,NULL,'',NULL,NULL,NULL),(2047,'对话消息导出',2042,5,'#','',NULL,'',1,0,'F','0','0','system:messages:export','#',NULL,'2026-06-25 16:35:32',NULL,NULL,'',NULL,NULL,NULL),(2048,'会话与出勤关联',3,12,'queries','system/queries/index','','',1,0,'C','0','0','system:queries:list','#',NULL,'2026-07-05 16:06:34',NULL,NULL,NULL,NULL,NULL,NULL),(2049,'会话与出勤关联查询',2048,1,'#','',NULL,'',1,0,'F','0','0','system:queries:query','#',NULL,'2026-06-25 16:35:46',NULL,NULL,'',NULL,NULL,NULL),(2050,'会话与出勤关联新增',2048,2,'#','',NULL,'',1,0,'F','0','0','system:queries:add','#',NULL,'2026-06-25 16:35:46',NULL,NULL,'',NULL,NULL,NULL),(2051,'会话与出勤关联修改',2048,3,'#','',NULL,'',1,0,'F','0','0','system:queries:edit','#',NULL,'2026-06-25 16:35:46',NULL,NULL,'',NULL,NULL,NULL),(2052,'会话与出勤关联删除',2048,4,'#','',NULL,'',1,0,'F','0','0','system:queries:remove','#',NULL,'2026-06-25 16:35:46',NULL,NULL,'',NULL,NULL,NULL),(2053,'会话与出勤关联导出',2048,5,'#','',NULL,'',1,0,'F','0','0','system:queries:export','#',NULL,'2026-06-25 16:35:46',NULL,NULL,'',NULL,NULL,NULL),(1977000000000000090,'评估报告',2073682829139914754,13,'report','teaching/report/index','','',1,0,'C','0','0','teaching:report:list','#',NULL,'2026-07-05 16:06:34',1,'2026-07-05 16:20:19',NULL,NULL,NULL,NULL),(1977000000000000091,'报告生成',1977000000000000090,1,'#','','','',1,0,'F','0','0','education:assessment:report:generate','#',103,'2026-07-01 10:49:19',NULL,'2026-07-01 10:49:19','',NULL,NULL,NULL),(1977000000000000092,'报告审核',1977000000000000090,2,'#','','','',1,0,'F','0','0','education:assessment:report:review','#',103,'2026-07-01 10:49:19',NULL,'2026-07-01 10:49:19','',NULL,NULL,NULL),(1977000000000000093,'报告发布',1977000000000000090,3,'#','','','',1,0,'F','0','0','education:assessment:report:publish','#',103,'2026-07-01 10:49:19',NULL,'2026-07-01 10:49:19','',NULL,NULL,NULL),(1977000000000000094,'报告导出',1977000000000000090,4,'#','','','',1,0,'F','0','0','education:assessment:report:export','#',103,'2026-07-01 10:49:19',NULL,'2026-07-01 10:49:19','',NULL,NULL,NULL),(1977000000000000095,'班级看板',1977000000000000090,5,'#','','','',1,0,'F','0','0','education:assessment:report:dashboard','#',103,'2026-07-01 10:49:19',NULL,'2026-07-01 10:49:19','',NULL,NULL,NULL),(2073682829139914754,'教学管理',0,3,'edu','',NULL,'',1,0,'M','0','0',NULL,'material-symbols:book',NULL,'2026-07-05 16:18:08',NULL,'2026-07-05 16:18:08','',NULL,NULL,NULL),(2073690749609054210,'教材知识库',2073682829139914754,8,'rag-knowledge','teaching/rag-knowledge/index',NULL,'',1,0,'C','0','0',NULL,'icon-park-solid:brain',NULL,'2026-07-05 16:49:37',NULL,'2026-07-05 16:49:37','',NULL,NULL,NULL),(2074027664821841922,'教师管理',2073682829139914754,4,'teacher','teaching/teacher/index',NULL,'',1,0,'C','0','0',NULL,'#',NULL,'2026-07-06 15:08:24',1,'2026-07-06 15:09:35','',NULL,NULL,NULL),(2074027913099472897,'作业管理',2073682829139914754,4,'homework','teaching/homework/index',NULL,'',1,0,'C','0','0',NULL,'#',NULL,'2026-07-06 15:09:23',NULL,'2026-07-06 15:09:23','',NULL,NULL,NULL),(2075460905323806721,'图谱知识库',2073682829139914754,1,'graphRAG','operator/graphRAG/index',NULL,'',1,0,'C','0','0',NULL,'#',NULL,'2026-07-10 14:03:35',1,'2026-07-10 14:23:02','',NULL,NULL,NULL),(2075462626791997442,'知识图谱列表',2073682829139914754,1,'graph','operator/graphInstance/index',NULL,'',1,0,'C','0','0',NULL,'#',NULL,'2026-07-10 14:10:25',NULL,'2026-07-10 14:10:25','',NULL,NULL,NULL),(2075463054871052289,'知识图谱可视化',2073682829139914754,1,'graphVisualization','operator/graphVisualization/index',NULL,'',1,0,'C','0','0',NULL,'#',NULL,'2026-07-10 14:12:07',1,'2026-07-10 14:23:17','',NULL,NULL,NULL);
/*!40000 ALTER TABLE `sys_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) NOT NULL COMMENT '角色权限字符串',
  `role_sort` int NOT NULL COMMENT '显示顺序',
  `data_scope` char(1) DEFAULT '1' COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  `menu_check_strictly` tinyint(1) DEFAULT '1' COMMENT '菜单树选择项是否关联显示',
  `dept_check_strictly` tinyint(1) DEFAULT '1' COMMENT '部门树选择项是否关联显示',
  `status` char(1) NOT NULL COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_dept` varchar(100) DEFAULT NULL,
  `tenant_id` bigint DEFAULT NULL,
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb3 COMMENT='角色信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'超级管理员','admin',1,'1',1,1,'0','0',NULL,'2026-06-25 11:09:39',NULL,NULL,'超级管理员',NULL,NULL),(2,'普通角色','common',2,'2',1,1,'0','0',NULL,'2026-06-25 11:09:39',NULL,NULL,'普通角色',NULL,NULL);
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_menu`
--

DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `create_dept` varchar(100) DEFAULT NULL,
  `tenant_id` bigint DEFAULT NULL,
  PRIMARY KEY (`role_id`,`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='角色和菜单关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_menu`
--

LOCK TABLES `sys_role_menu` WRITE;
/*!40000 ALTER TABLE `sys_role_menu` DISABLE KEYS */;
INSERT INTO `sys_role_menu` VALUES (1,1,NULL,NULL),(1,2,NULL,NULL),(1,3,NULL,NULL),(1,100,NULL,NULL),(1,101,NULL,NULL),(1,102,NULL,NULL),(1,103,NULL,NULL),(1,104,NULL,NULL),(1,105,NULL,NULL),(1,106,NULL,NULL),(1,107,NULL,NULL),(1,109,NULL,NULL),(1,110,NULL,NULL),(1,111,NULL,NULL),(1,112,NULL,NULL),(1,113,NULL,NULL),(1,114,NULL,NULL),(1,115,NULL,NULL),(1,116,NULL,NULL),(1,117,NULL,NULL),(1,500,NULL,NULL),(1,501,NULL,NULL),(1,2000,NULL,NULL),(1,2006,NULL,NULL),(1,2012,NULL,NULL),(1,2018,NULL,NULL),(1,2024,NULL,NULL),(1,2030,NULL,NULL),(1,2036,NULL,NULL),(1,2042,NULL,NULL),(1,2048,NULL,NULL),(1,1977000000000000090,NULL,NULL),(1,1977000000000000091,NULL,NULL),(1,1977000000000000092,NULL,NULL),(1,1977000000000000093,NULL,NULL),(1,1977000000000000094,NULL,NULL),(1,1977000000000000095,NULL,NULL),(2,1,NULL,NULL),(2,2,NULL,NULL),(2,3,NULL,NULL),(2,4,NULL,NULL),(2,108,NULL,NULL),(2,1000,NULL,NULL),(2,1001,NULL,NULL),(2,1002,NULL,NULL),(2,1003,NULL,NULL),(2,1004,NULL,NULL),(2,1005,NULL,NULL),(2,1006,NULL,NULL),(2,1007,NULL,NULL),(2,1008,NULL,NULL),(2,1009,NULL,NULL),(2,1010,NULL,NULL),(2,1011,NULL,NULL),(2,1012,NULL,NULL),(2,1013,NULL,NULL),(2,1014,NULL,NULL),(2,1015,NULL,NULL),(2,1016,NULL,NULL),(2,1017,NULL,NULL),(2,1018,NULL,NULL),(2,1019,NULL,NULL),(2,1020,NULL,NULL),(2,1021,NULL,NULL),(2,1022,NULL,NULL),(2,1023,NULL,NULL),(2,1024,NULL,NULL),(2,1025,NULL,NULL),(2,1026,NULL,NULL),(2,1027,NULL,NULL),(2,1028,NULL,NULL),(2,1029,NULL,NULL),(2,1030,NULL,NULL),(2,1031,NULL,NULL),(2,1032,NULL,NULL),(2,1033,NULL,NULL),(2,1034,NULL,NULL),(2,1035,NULL,NULL),(2,1036,NULL,NULL),(2,1037,NULL,NULL),(2,1038,NULL,NULL),(2,1039,NULL,NULL),(2,1040,NULL,NULL),(2,1041,NULL,NULL),(2,1042,NULL,NULL),(2,1043,NULL,NULL),(2,1044,NULL,NULL),(2,1045,NULL,NULL),(2,1046,NULL,NULL),(2,1047,NULL,NULL),(2,1048,NULL,NULL),(2,1049,NULL,NULL),(2,1050,NULL,NULL),(2,1051,NULL,NULL),(2,1052,NULL,NULL),(2,1053,NULL,NULL),(2,1054,NULL,NULL),(2,1055,NULL,NULL),(2,1056,NULL,NULL),(2,1057,NULL,NULL),(2,1058,NULL,NULL),(2,1059,NULL,NULL),(2,1060,NULL,NULL);
/*!40000 ALTER TABLE `sys_role_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `open_id` varchar(100) DEFAULT NULL COMMENT '微信用户标识',
  `dept_id` bigint DEFAULT NULL COMMENT '部门ID',
  `tenant_id` varchar(20) DEFAULT '000000' COMMENT '租户编号',
  `user_name` varchar(30) NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) NOT NULL COMMENT '用户昵称',
  `user_type` varchar(10) DEFAULT 'sys_user' COMMENT '用户类型',
  `email` varchar(50) DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) DEFAULT '' COMMENT '手机号码',
  `sex` char(1) DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) DEFAULT '' COMMENT '密码',
  `status` char(1) DEFAULT '0' COMMENT '账号状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime DEFAULT NULL COMMENT '最后登录时间',
  `pwd_update_date` datetime DEFAULT NULL COMMENT '密码最后更新时间',
  `create_by` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `user_grade` char(1) DEFAULT '0' COMMENT '用户等级',
  `user_balance` double(20,2) DEFAULT '0.00' COMMENT '账户余额',
  `wx_avatar` varchar(500) DEFAULT NULL COMMENT '微信头像地址',
  `domain_name` varchar(255) DEFAULT NULL COMMENT '注册域名',
  `create_dept` bigint DEFAULT NULL COMMENT '创建部门',
  `krole_group_type` varchar(50) DEFAULT NULL COMMENT '关联知识库角色/角色组',
  `krole_group_ids` text COMMENT '关联知识库角色/角色组id',
  `user_plan` varchar(255) DEFAULT 'Free' COMMENT '用户套餐',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb3 COMMENT='用户信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,NULL,103,'000000','admin','若依','sys_user','ry@163.com','15888888888','1','','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','0','0','127.0.0.1','2026-10-10 16:02:45','2026-06-25 11:09:39',NULL,'2026-06-25 11:09:39',1,'2026-10-10 16:02:45','管理员','0',0.00,NULL,NULL,NULL,NULL,NULL,'Free'),(2,NULL,105,'000000','ry','若依','sys_user','ry@qq.com','15666666666','1','','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','0','0','127.0.0.1','2026-06-25 11:09:39','2026-06-25 11:09:39',NULL,'2026-06-25 11:09:39',NULL,NULL,'测试员','0',0.00,NULL,NULL,NULL,NULL,NULL,'Free');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_dept` varchar(100) DEFAULT NULL,
  `tenant_id` bigint DEFAULT NULL,
  PRIMARY KEY (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='用户和角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (1,1,NULL,NULL),(2,2,NULL,NULL);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-10-10 16:30:48
