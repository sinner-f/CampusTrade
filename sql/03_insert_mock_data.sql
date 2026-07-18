USE campus_secondhand;

INSERT INTO product_category (id, name, code, sort_order, enabled) VALUES
(1, '数码电子', 'DIGITAL', 1, 1),
(2, '图书教材', 'BOOK', 2, 1),
(3, '生活用品', 'DAILY', 3, 1),
(4, '服饰鞋包', 'CLOTHING', 4, 1),
(5, '运动户外', 'SPORT', 5, 1),
(6, '美妆个护', 'BEAUTY', 6, 1),
(7, '其他', 'OTHER', 99, 1)
ON DUPLICATE KEY UPDATE name = VALUES(name), sort_order = VALUES(sort_order), enabled = VALUES(enabled);

INSERT INTO user_account (id, email, phone, password_hash, nickname, avatar, contact, role, status, register_type, last_login_at) VALUES
(1, 'admin@example.com', '13800000001', '$2a$10$O22eMwG7F1T8ebxiXInaoeQ3pDrAjlW1kDzH5uvxT8LAhre1NxEwa', '管理员', '/uploads/avatars/default-avatar.svg', 'admin-wechat', 'ADMIN', 'NORMAL', 'EMAIL', NOW()),
(2, 'seller@example.com', '13800000002', '$2a$10$O22eMwG7F1T8ebxiXInaoeQ3pDrAjlW1kDzH5uvxT8LAhre1NxEwa', '校园卖家', '/uploads/avatars/default-avatar.svg', 'seller-wechat', 'USER', 'NORMAL', 'EMAIL', NOW()),
(3, 'buyer@example.com', '13800000003', '$2a$10$O22eMwG7F1T8ebxiXInaoeQ3pDrAjlW1kDzH5uvxT8LAhre1NxEwa', '校园买家', '/uploads/avatars/default-avatar.svg', 'buyer-wechat', 'USER', 'NORMAL', 'EMAIL', NOW()),
(4, 'student004@example.com', '13800000004', '$2a$10$O22eMwG7F1T8ebxiXInaoeQ3pDrAjlW1kDzH5uvxT8LAhre1NxEwa', '运动同学', '/uploads/avatars/default-avatar.svg', 'sport-wechat', 'USER', 'NORMAL', 'EMAIL', NOW())
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), avatar = VALUES(avatar), role = VALUES(role), status = VALUES(status);

INSERT INTO product (id, seller_id, title, description, price, category_code, condition_level, status, audit_result, audit_reason, view_count, favorite_count, sold_at, off_shelf_at) VALUES
(1001, 2, '九成新 iPhone 13', '蓝色 128G，无维修记录，配原装充电线。', 2500.00, 'DIGITAL', '九成新', 'ON_SALE', 'PASS', NULL, 32, 1, NULL, NULL),
(1002, 2, '高等数学教材上下册', '教材有少量笔记，适合期末复习。', 35.00, 'BOOK', '八成新', 'SOLD', 'PASS', NULL, 14, 0, NOW(), NULL),
(1003, 4, '宿舍折叠桌', '桌面干净，适合床上学习。', 28.00, 'DAILY', '七成新', 'OFF_SHELF', 'PASS', '卖家主动下架', 9, 0, NULL, NOW()),
(1004, 2, '待审核蓝牙耳机', 'AI 审核超时后进入人工审核。', 99.00, 'DIGITAL', '九成新', 'PENDING_REVIEW', 'MANUAL_REVIEW', '需要人工确认描述', 0, 0, NULL, NULL),
(1005, 4, '违规示例商品', '演示被拒绝状态，不用于真实交易。', 10.00, 'OTHER', '一般', 'REJECTED', 'REJECT', '商品内容不符合平台规则', 0, 0, NULL, NULL)
ON DUPLICATE KEY UPDATE title = VALUES(title), status = VALUES(status), audit_result = VALUES(audit_result);

INSERT INTO product_image (id, product_id, url, sort_order) VALUES
(2001, 1001, '/uploads/products/2026/06/demo-product-1.jpg', 1),
(2002, 1002, '/uploads/products/2026/06/demo-product-2.jpg', 1)
ON DUPLICATE KEY UPDATE url = VALUES(url);

INSERT INTO file_record (id, uploader_id, file_type, original_name, stored_name, url, local_path, size_bytes, content_type, status) VALUES
(3001, 2, 'PRODUCT_IMAGE', 'phone-demo.jpg', 'demo-product-1.jpg', '/uploads/products/2026/06/demo-product-1.jpg', 'uploads/products/2026/06/demo-product-1.jpg', 22833, 'image/jpeg', 'NORMAL'),
(3002, 2, 'PRODUCT_IMAGE', 'book-demo.jpg', 'demo-product-2.jpg', '/uploads/products/2026/06/demo-product-2.jpg', 'uploads/products/2026/06/demo-product-2.jpg', 21703, 'image/jpeg', 'NORMAL'),
(3003, 1, 'AVATAR', 'default-avatar.svg', 'default-avatar.svg', '/uploads/avatars/default-avatar.svg', 'uploads/avatars/default-avatar.svg', 256, 'image/svg+xml', 'NORMAL')
ON DUPLICATE KEY UPDATE url = VALUES(url), status = VALUES(status);

INSERT INTO product_order (id, product_id, buyer_id, seller_id, price, status, remark, reject_reason, accepted_at, completed_at, cancelled_at) VALUES
(4501, 1002, 3, 2, 35.00, 'COMPLETED', '演示已完成订单', NULL, NOW(), NOW(), NULL)
ON DUPLICATE KEY UPDATE status = VALUES(status), remark = VALUES(remark);

INSERT INTO ai_generate_log (id, user_id, request_text, generated_title, generated_desc, model_name, success, error_message) VALUES
(4001, 2, 'iPhone 13 九成新 128G 蓝色', '九成新 iPhone 13 128G 蓝色', '成色良好，适合日常学习和拍照。', 'deepseek-chat', 1, NULL)
ON DUPLICATE KEY UPDATE generated_title = VALUES(generated_title), success = VALUES(success);

INSERT INTO ai_audit_log (id, user_id, target_type, target_id, content, result, risk_level, reason, model_name, success, error_message) VALUES
(4101, 2, 'PRODUCT', 1001, '九成新 iPhone 13', 'PASS', 'LOW', NULL, 'deepseek-chat', 1, NULL),
(4102, 2, 'PRODUCT', 1004, '待审核蓝牙耳机', 'MANUAL_REVIEW', 'MEDIUM', '需要人工确认描述', 'deepseek-chat', 1, NULL),
(4103, 4, 'PRODUCT', 1005, '违规示例商品', 'REJECT', 'HIGH', '商品内容不符合平台规则', 'deepseek-chat', 1, NULL)
ON DUPLICATE KEY UPDATE result = VALUES(result), risk_level = VALUES(risk_level), reason = VALUES(reason);

INSERT INTO product_audit_log (id, product_id, audit_type, audit_result, risk_level, reason, auditor_id) VALUES
(4201, 1001, 'AI', 'PASS', 'LOW', NULL, NULL),
(4202, 1004, 'AI', 'MANUAL_REVIEW', 'MEDIUM', '需要人工确认描述', NULL),
(4203, 1005, 'AI', 'REJECT', 'HIGH', '商品内容不符合平台规则', NULL),
(4204, 1001, 'MANUAL', 'PASS', 'LOW', '人工抽检通过', 1)
ON DUPLICATE KEY UPDATE audit_result = VALUES(audit_result), reason = VALUES(reason);

INSERT INTO conversation (id, product_id, buyer_id, seller_id, contact_round, status, last_message_id, last_msg_preview, last_msg_at, buyer_unread, seller_unread) VALUES
(5001, 1001, 3, 2, 1, 'NORMAL', 6002, '可以便宜一点吗？', NOW(), 0, 1),
(5002, 1002, 3, 2, 1, 'CLOSED', 6004, '谢谢，已收到。', NOW(), 0, 0)
ON DUPLICATE KEY UPDATE status = VALUES(status), last_msg_preview = VALUES(last_msg_preview);

INSERT INTO message_record (id, conversation_id, sender_id, receiver_id, content, message_type, is_read, read_at) VALUES
(6001, 5001, 3, 2, '你好，请问手机还在吗？', 'TEXT', 1, NOW()),
(6002, 5001, 3, 2, '可以便宜一点吗？', 'TEXT', 0, NULL),
(6003, 5002, 2, 3, '教材今天可以取。', 'TEXT', 1, NOW()),
(6004, 5002, 3, 2, '谢谢，已收到。', 'TEXT', 1, NOW())
ON DUPLICATE KEY UPDATE content = VALUES(content), is_read = VALUES(is_read);

INSERT INTO favorite (id, user_id, product_id) VALUES
(7001, 3, 1001)
ON DUPLICATE KEY UPDATE created_at = created_at;

INSERT INTO report (id, reporter_id, target_type, target_id, reason, status, handle_result, handler_id, handled_at) VALUES
(8001, 3, 'PRODUCT', 1005, '商品信息不真实', 'PENDING', NULL, NULL, NULL),
(8002, 2, 'MESSAGE', 6002, '消息骚扰', 'RESOLVED', '已提醒用户规范沟通', 1, NOW()),
(8003, 3, 'PRODUCT', 1003, '重复举报演示', 'REJECTED', '证据不足', 1, NOW())
ON DUPLICATE KEY UPDATE status = VALUES(status), handle_result = VALUES(handle_result);

INSERT INTO admin_operation_log (id, admin_id, operation_type, target_type, target_id, content) VALUES
(9001, 1, 'PRODUCT_AUDIT', 'PRODUCT', 1001, '人工抽检通过商品'),
(9002, 1, 'USER_STATUS_CHANGE', 'USER', 4, '演示用户状态检查'),
(9003, 1, 'REPORT_HANDLE', 'REPORT', 8002, '处理消息举报')
ON DUPLICATE KEY UPDATE content = VALUES(content);
