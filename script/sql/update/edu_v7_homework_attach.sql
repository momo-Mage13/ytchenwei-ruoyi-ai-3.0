-- =====================================================================
-- edu_v7_homework_attach.sql  P11 作业附件
-- 教师布置作业可上传附件（学生下载查看要求）；学生提交作业可上传附件（源码包/文档/截图，教师批阅下载）
-- 幂等脚本，可重复执行
-- =====================================================================

-- 1. 附件元数据表（文件本体存本地磁盘 edu.file.base-dir，见 application-dev.yml）
-- 审计列与 BaseEntity 对齐：create_dept/create_by/update_by 均为 BIGINT
CREATE TABLE IF NOT EXISTS edu_attachment (
  id            BIGINT       NOT NULL                COMMENT '附件ID（雪花ID）',
  original_name VARCHAR(255) NOT NULL                COMMENT '原始文件名',
  stored_name   VARCHAR(160) NOT NULL                COMMENT '存储相对路径（yyyyMM/uuid.ext）',
  file_size     BIGINT       NOT NULL DEFAULT 0      COMMENT '文件大小（字节）',
  content_type  VARCHAR(120)          DEFAULT NULL   COMMENT 'MIME类型',
  upload_by     BIGINT                DEFAULT NULL   COMMENT '上传人用户ID',
  create_dept   BIGINT                DEFAULT NULL   COMMENT '创建部门',
  create_by     BIGINT                DEFAULT NULL   COMMENT '创建者',
  create_time   DATETIME              DEFAULT NULL   COMMENT '上传时间',
  update_by     BIGINT                DEFAULT NULL   COMMENT '更新者',
  update_time   DATETIME              DEFAULT NULL   COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_upload_by (upload_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业附件表';

-- 2. edu_homework 增加 attachment_ids（教师附件，逗号分隔ID）
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'edu_homework' AND COLUMN_NAME = 'attachment_ids');
SET @ddl := IF(@col_exists = 0,
  'ALTER TABLE edu_homework ADD COLUMN attachment_ids VARCHAR(500) DEFAULT NULL COMMENT ''作业要求附件ID串（逗号分隔）''',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. edu_code_submission 增加 attachment_ids（学生提交附件）
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'edu_code_submission' AND COLUMN_NAME = 'attachment_ids');
SET @ddl := IF(@col_exists = 0,
  'ALTER TABLE edu_code_submission ADD COLUMN attachment_ids VARCHAR(500) DEFAULT NULL COMMENT ''提交附件ID串（逗号分隔）''',
  'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
