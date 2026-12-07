ALTER TABLE mock_wanda_api
    CHANGE COLUMN api_name api_cn_name VARCHAR(100) NOT NULL COMMENT '接口中文名称',
    CHANGE COLUMN apiname api_name VARCHAR(100) NOT NULL COMMENT '万达中台接口唯一标识，对应请求头 apiname';

ALTER TABLE mock_wanda_api
    DROP INDEX uk_wanda_apiname,
    ADD UNIQUE KEY uk_wanda_api_name (api_name);
