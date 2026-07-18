USE campus_secondhand;

DELIMITER //
CREATE PROCEDURE add_index_if_missing(
  IN table_name_value VARCHAR(64),
  IN index_name_value VARCHAR(64),
  IN ddl_value TEXT
)
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = table_name_value
      AND index_name = index_name_value
  ) THEN
    SET @ddl = ddl_value;
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END//
DELIMITER ;

CALL add_index_if_missing('product', 'idx_product_status_price', 'CREATE INDEX idx_product_status_price ON product(status, price)');
CALL add_index_if_missing('message_record', 'idx_message_receiver_created', 'CREATE INDEX idx_message_receiver_created ON message_record(receiver_id, created_at)');
CALL add_index_if_missing('favorite', 'idx_favorite_created', 'CREATE INDEX idx_favorite_created ON favorite(created_at)');
CALL add_index_if_missing('product_order', 'idx_product_order_buyer_created', 'CREATE INDEX idx_product_order_buyer_created ON product_order(buyer_id, created_at)');
CALL add_index_if_missing('product_order', 'idx_product_order_seller_created', 'CREATE INDEX idx_product_order_seller_created ON product_order(seller_id, created_at)');
CALL add_index_if_missing('report', 'idx_report_handler', 'CREATE INDEX idx_report_handler ON report(handler_id, handled_at)');
CALL add_index_if_missing('admin_operation_log', 'idx_admin_log_operation', 'CREATE INDEX idx_admin_log_operation ON admin_operation_log(operation_type, created_at)');

DROP PROCEDURE add_index_if_missing;
