-- 万达中台Mock配置表新增 target_url 字段
ALTER TABLE mock_wanda_api
    ADD COLUMN target_url VARCHAR(512) DEFAULT NULL COMMENT '转发地址，为空则使用全局配置' AFTER file_id;
