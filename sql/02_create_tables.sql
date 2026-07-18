USE campus_secondhand;

CREATE TABLE IF NOT EXISTS user_account (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  email VARCHAR(100) NULL COMMENT '邮箱账号',
  phone VARCHAR(20) NULL COMMENT '手机号账号',
  password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
  nickname VARCHAR(50) NOT NULL COMMENT '昵称',
  avatar VARCHAR(255) NULL COMMENT '头像URL',
  contact VARCHAR(100) NULL COMMENT '联系方式',
  role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER/ADMIN',
  status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/BANNED/CANCELLED',
  register_type VARCHAR(20) NULL COMMENT 'EMAIL/PHONE',
  last_login_at DATETIME NULL COMMENT '最近登录时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  cancelled_at DATETIME NULL COMMENT '注销时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_email (email),
  UNIQUE KEY uk_user_phone (phone),
  KEY idx_user_status (status),
  KEY idx_user_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS auth_token_blacklist (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  token_jti VARCHAR(100) NOT NULL COMMENT 'JWT唯一ID',
  user_id BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  expire_at DATETIME NOT NULL COMMENT 'Token过期时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_token_jti (token_jti),
  KEY idx_token_user_id (user_id),
  KEY idx_token_expire_at (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Token黑名单表';

CREATE TABLE IF NOT EXISTS auth_verification_code (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  target_type VARCHAR(20) NOT NULL COMMENT 'EMAIL/PHONE',
  target VARCHAR(100) NOT NULL COMMENT '邮箱或手机号',
  code VARCHAR(10) NOT NULL COMMENT '验证码',
  scene VARCHAR(20) NOT NULL COMMENT 'REGISTER/RESET_PASSWORD',
  status VARCHAR(20) NOT NULL DEFAULT 'UNUSED' COMMENT 'UNUSED/USED/EXPIRED',
  expire_at DATETIME NOT NULL COMMENT '过期时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  used_at DATETIME NULL COMMENT '使用时间',
  PRIMARY KEY (id),
  KEY idx_code_target (target_type, target, scene),
  KEY idx_code_expire_at (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='验证码表';

CREATE TABLE IF NOT EXISTS product_category (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  code VARCHAR(50) NOT NULL COMMENT '分类编码',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_category_code (code),
  KEY idx_category_enabled_sort (enabled, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

CREATE TABLE IF NOT EXISTS product (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  seller_id BIGINT UNSIGNED NOT NULL COMMENT '卖家用户ID',
  title VARCHAR(100) NOT NULL COMMENT '商品标题',
  description TEXT NULL COMMENT '商品描述',
  price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品价格',
  category_code VARCHAR(50) NOT NULL COMMENT '分类编码',
  condition_level VARCHAR(20) NOT NULL COMMENT '成色等级',
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW' COMMENT '商品状态',
  audit_result VARCHAR(30) NULL COMMENT '审核结果',
  audit_reason VARCHAR(255) NULL COMMENT '审核原因',
  view_count INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
  favorite_count INT NOT NULL DEFAULT 0 COMMENT '收藏次数',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  sold_at DATETIME NULL COMMENT '售出时间',
  off_shelf_at DATETIME NULL COMMENT '下架时间',
  PRIMARY KEY (id),
  KEY idx_product_seller_status (seller_id, status, created_at),
  KEY idx_product_category_status_created (category_code, status, created_at),
  KEY idx_product_status_created (status, created_at),
  KEY idx_product_price (price),
  KEY idx_product_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

CREATE TABLE IF NOT EXISTS product_image (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '图片关系ID',
  product_id BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  url VARCHAR(255) NOT NULL COMMENT '图片URL',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_product_image_product_id (product_id),
  UNIQUE KEY uk_product_image_sort (product_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品图片表';

CREATE TABLE IF NOT EXISTS product_order (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  product_id BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  buyer_id BIGINT UNSIGNED NOT NULL COMMENT '买家ID',
  seller_id BIGINT UNSIGNED NOT NULL COMMENT '卖家ID',
  price DECIMAL(10,2) NOT NULL COMMENT '下单价格',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ACCEPTED/COMPLETED/REJECTED/CANCELLED',
  remark VARCHAR(200) NULL COMMENT '买家留言',
  reject_reason VARCHAR(255) NULL COMMENT '拒绝原因',
  active_product_id BIGINT UNSIGNED GENERATED ALWAYS AS (
    CASE WHEN status IN ('PENDING', 'ACCEPTED') THEN product_id ELSE NULL END
  ) STORED COMMENT '活跃订单唯一约束辅助列',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  accepted_at DATETIME NULL COMMENT '接单时间',
  completed_at DATETIME NULL COMMENT '完成时间',
  cancelled_at DATETIME NULL COMMENT '取消时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_product_order_active_product (active_product_id),
  KEY idx_product_order_product (product_id),
  KEY idx_product_order_buyer (buyer_id, status, created_at),
  KEY idx_product_order_seller (seller_id, status, created_at),
  KEY idx_product_order_status_created (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品订单表';

CREATE TABLE IF NOT EXISTS product_audit_log (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  product_id BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  audit_type VARCHAR(20) NOT NULL COMMENT 'AI/MANUAL',
  audit_result VARCHAR(30) NOT NULL COMMENT '审核结果',
  risk_level VARCHAR(20) NULL COMMENT '风险等级',
  reason VARCHAR(255) NULL COMMENT '审核原因',
  auditor_id BIGINT UNSIGNED NULL COMMENT '人工审核管理员ID',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_audit_product_id (product_id),
  KEY idx_audit_result_created (audit_result, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品审核日志表';

CREATE TABLE IF NOT EXISTS file_record (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '文件记录ID',
  uploader_id BIGINT UNSIGNED NOT NULL COMMENT '上传者用户ID',
  file_type VARCHAR(20) NOT NULL COMMENT 'PRODUCT_IMAGE/AVATAR',
  original_name VARCHAR(255) NULL COMMENT '原始文件名',
  stored_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
  url VARCHAR(255) NOT NULL COMMENT '访问URL',
  local_path VARCHAR(500) NOT NULL COMMENT '本地路径',
  size_bytes BIGINT UNSIGNED NOT NULL COMMENT '文件大小',
  content_type VARCHAR(100) NULL COMMENT 'MIME类型',
  status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/DELETED',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_file_uploader_id (uploader_id),
  KEY idx_file_type (file_type),
  KEY idx_file_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件记录表';

CREATE TABLE IF NOT EXISTS ai_generate_log (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  user_id BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  request_text TEXT NULL COMMENT '请求内容',
  generated_title VARCHAR(100) NULL COMMENT '生成标题',
  generated_desc TEXT NULL COMMENT '生成描述',
  model_name VARCHAR(100) NULL COMMENT '模型名称',
  success TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功',
  error_message VARCHAR(500) NULL COMMENT '错误信息',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_ai_generate_user_created (user_id, created_at),
  KEY idx_ai_generate_success (success)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI生成日志表';

CREATE TABLE IF NOT EXISTS ai_audit_log (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  user_id BIGINT UNSIGNED NULL COMMENT '用户ID',
  target_type VARCHAR(30) NULL COMMENT 'PRODUCT/MESSAGE/USER_PROFILE',
  target_id BIGINT UNSIGNED NULL COMMENT '目标ID',
  content TEXT NULL COMMENT '审核内容',
  result VARCHAR(30) NULL COMMENT 'PASS/REJECT/MANUAL_REVIEW/ERROR',
  risk_level VARCHAR(20) NULL COMMENT '风险等级',
  reason VARCHAR(255) NULL COMMENT '审核原因',
  model_name VARCHAR(100) NULL COMMENT '模型名称',
  success TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功',
  error_message VARCHAR(500) NULL COMMENT '错误信息',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_ai_audit_target (target_type, target_id),
  KEY idx_ai_audit_result_created (result, created_at),
  KEY idx_ai_audit_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI审核日志表';

CREATE TABLE IF NOT EXISTS conversation (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  product_id BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  buyer_id BIGINT UNSIGNED NOT NULL COMMENT '买家ID',
  seller_id BIGINT UNSIGNED NOT NULL COMMENT '卖家ID',
  contact_round INT NOT NULL DEFAULT 1 COMMENT '联系轮次',
  status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/CLOSED',
  last_message_id BIGINT UNSIGNED NULL COMMENT '最后消息ID',
  last_msg_preview VARCHAR(120) NULL COMMENT '最后消息摘要',
  last_msg_at DATETIME NULL COMMENT '最后消息时间',
  buyer_unread INT NOT NULL DEFAULT 0 COMMENT '买家未读数',
  seller_unread INT NOT NULL DEFAULT 0 COMMENT '卖家未读数',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  closed_at DATETIME NULL COMMENT '关闭时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_conversation_round (product_id, buyer_id, seller_id, contact_round),
  KEY idx_conversation_buyer (buyer_id, status, updated_at),
  KEY idx_conversation_seller (seller_id, status, updated_at),
  KEY idx_conversation_product (product_id),
  KEY idx_conversation_last_message (last_message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话表';

CREATE TABLE IF NOT EXISTS message_record (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  conversation_id BIGINT UNSIGNED NOT NULL COMMENT '会话ID',
  sender_id BIGINT UNSIGNED NOT NULL COMMENT '发送者ID',
  receiver_id BIGINT UNSIGNED NOT NULL COMMENT '接收者ID',
  content TEXT NOT NULL COMMENT '消息内容',
  message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT' COMMENT 'TEXT/IMAGE',
  is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读',
  read_at DATETIME NULL COMMENT '已读时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_message_conversation_created (conversation_id, created_at),
  KEY idx_message_receiver_read (receiver_id, is_read),
  KEY idx_message_sender_created (sender_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

CREATE TABLE IF NOT EXISTS favorite (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  user_id BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  product_id BIGINT UNSIGNED NOT NULL COMMENT '商品ID',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorite_user_product (user_id, product_id),
  KEY idx_favorite_user_created (user_id, created_at),
  KEY idx_favorite_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

CREATE TABLE IF NOT EXISTS report (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '举报ID',
  reporter_id BIGINT UNSIGNED NOT NULL COMMENT '举报人ID',
  target_type VARCHAR(30) NOT NULL COMMENT 'PRODUCT/MESSAGE/USER',
  target_id BIGINT UNSIGNED NOT NULL COMMENT '目标ID',
  reason VARCHAR(255) NOT NULL COMMENT '举报原因',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/RESOLVED/REJECTED',
  handle_result VARCHAR(255) NULL COMMENT '处理结果',
  handler_id BIGINT UNSIGNED NULL COMMENT '处理管理员ID',
  handled_at DATETIME NULL COMMENT '处理时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_report_target (target_type, target_id),
  KEY idx_report_status_created (status, created_at),
  KEY idx_report_reporter (reporter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报表';

CREATE TABLE IF NOT EXISTS admin_operation_log (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  admin_id BIGINT UNSIGNED NOT NULL COMMENT '管理员ID',
  operation_type VARCHAR(50) NOT NULL COMMENT '操作类型',
  target_type VARCHAR(30) NULL COMMENT '目标类型',
  target_id BIGINT UNSIGNED NULL COMMENT '目标ID',
  content VARCHAR(500) NULL COMMENT '操作说明',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_admin_log_admin_created (admin_id, created_at),
  KEY idx_admin_log_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员操作日志表';
