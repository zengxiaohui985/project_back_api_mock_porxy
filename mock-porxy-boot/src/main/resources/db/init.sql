-- Mock代理工具完整初始化脚本
-- 当前仅保留三类能力：万达中台、直连接口、证照库

CREATE DATABASE IF NOT EXISTS mock_proxy DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mock_proxy;

CREATE TABLE IF NOT EXISTS mock_wanda_api (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
                                              api_cn_name VARCHAR(100) NOT NULL COMMENT '接口中文名称',
    api_name VARCHAR(100) NOT NULL COMMENT '万达中台接口唯一标识，对应请求头 apiname',
    mock_enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用Mock：0-否，1-是',
    response_type VARCHAR(20) NOT NULL DEFAULT 'JSON' COMMENT '响应类型：JSON-JSON文本，FILE-文件流',
    mock_body LONGTEXT NULL COMMENT 'Mock响应体JSON',
    file_id VARCHAR(100) DEFAULT NULL COMMENT 'Mock文件TOS文件ID',
    target_url VARCHAR(512) DEFAULT NULL COMMENT '转发地址，为空则使用全局配置',
    file_name VARCHAR(255) DEFAULT NULL COMMENT 'Mock文件名',
    content_type VARCHAR(100) DEFAULT NULL COMMENT 'Mock文件Content-Type',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-有效',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_wanda_api_name (api_name)
    ) COMMENT='万达中台Mock配置表';

CREATE TABLE IF NOT EXISTS mock_direct_api (
                                               id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
                                               api_name VARCHAR(100) NOT NULL COMMENT '接口名称',
    method VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    match_path VARCHAR(128) NOT NULL COMMENT '匹配路径，对应 /api/mock-proxy/direct 后的路径',
    target_url VARCHAR(128) NOT NULL COMMENT '真实转发地址',
    mock_enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用Mock：0-否，1-是',
    response_type VARCHAR(20) NOT NULL DEFAULT 'JSON' COMMENT '响应类型：JSON-JSON文本，FILE-文件流',
    mock_body LONGTEXT NULL COMMENT 'Mock响应体JSON',
    file_id VARCHAR(100) DEFAULT NULL COMMENT 'Mock文件TOS文件ID',
    file_name VARCHAR(255) DEFAULT NULL COMMENT 'Mock文件名',
    content_type VARCHAR(100) DEFAULT NULL COMMENT 'Mock文件Content-Type',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-有效',
    remark VARCHAR(128) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_direct_method_path (method, match_path)
    ) COMMENT='直连接口Mock配置表';

CREATE TABLE IF NOT EXISTS mock_zzk_cert_template (
                                                      id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
                                                      cert_name VARCHAR(100) NOT NULL COMMENT '证照名称',
    cat_main_code VARCHAR(100) NOT NULL COMMENT '证照版式编码',
    cert_uuid VARCHAR(128) NOT NULL COMMENT 'Mock证照ID',
    derive_uuid VARCHAR(128) NOT NULL COMMENT 'Mock派生ID',
    base_data_json LONGTEXT NOT NULL COMMENT '证照基础数据对象JSON',
    face_info_json LONGTEXT NOT NULL COMMENT '照面信息JSON',
    thumbnail_file_id VARCHAR(100) NOT NULL COMMENT '证照图片TOS文件ID',
    thumbnail_file_name VARCHAR(255) DEFAULT NULL COMMENT '证照图片文件名',
    thumbnail_content_type VARCHAR(100) DEFAULT NULL COMMENT '证照图片类型',
    derive_file_id VARCHAR(100) NOT NULL COMMENT '派生PDF文件ID',
    derive_file_name VARCHAR(255) DEFAULT NULL COMMENT '派生PDF文件名',
    derive_content_type VARCHAR(100) DEFAULT 'application/pdf' COMMENT '派生文件类型',
    mock_enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用Mock：0-否，1-是',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-有效',
    remark VARCHAR(128) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_zzk_cat_main_code (cat_main_code),
    UNIQUE KEY uk_zzk_cert_uuid (cert_uuid),
    UNIQUE KEY uk_zzk_derive_uuid (derive_uuid)
    ) COMMENT='证照库Mock证照模板表';
