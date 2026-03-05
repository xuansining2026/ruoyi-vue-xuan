-- ============================================
-- MinIO 快速配置脚本
-- ============================================
-- 使用说明：
-- 1. 将 'YOUR_SERVER_IP' 替换为你的服务器 IP 地址
-- 2. 如果修改了 MinIO 的用户名密码，也需要相应修改
-- 3. 执行此脚本后，需要清除 Redis 缓存
-- ============================================

-- 1. 更新 MinIO 配置
UPDATE sys_oss_config
SET
    endpoint = 'YOUR_SERVER_IP:9000',     -- 替换为你的服务器 IP，例如：192.168.1.100:9000
    access_key = 'ruoyi',                 -- MinIO 用户名
    secret_key = 'ruoyi123',              -- MinIO 密码
    bucket_name = 'ruoyi',                -- 存储桶名称
    prefix = 'videos/',                   -- 文件路径前缀
    domain = '',                          -- 自定义域名（可选，留空）
    is_https = 'N',                       -- 是否使用 HTTPS（开发环境用 N）
    region = '',                          -- 区域（MinIO 不需要，留空）
    access_policy = '1',                  -- 访问策略（1=公开访问）
    status = '1',                         -- 状态（1=启用）
    update_by = 1,
    update_time = NOW(),
    remark = 'MinIO 开发环境配置'
WHERE config_key = 'minio';

-- 2. 设置 MinIO 为默认 OSS 配置
-- 先删除旧配置（如果存在）
DELETE FROM sys_config WHERE config_key = 'sys.oss.default.config';

-- 插入新配置
INSERT INTO sys_config (
    config_name,
    config_key,
    config_value,
    config_type,
    create_by,
    create_time,
    remark
) VALUES (
    '默认OSS配置',
    'sys.oss.default.config',
    'minio',
    'Y',
    1,
    NOW(),
    '默认使用的OSS配置键'
);

-- 3. 验证配置
SELECT
    oss_config_id,
    config_key,
    endpoint,
    bucket_name,
    prefix,
    access_policy,
    status,
    remark
FROM sys_oss_config
WHERE config_key = 'minio';

-- 4. 验证默认配置
SELECT
    config_name,
    config_key,
    config_value
FROM sys_config
WHERE config_key = 'sys.oss.default.config';

-- ============================================
-- 执行完成后的操作：
-- ============================================
-- 1. 清除 Redis 缓存：
--    redis-cli
--    DEL sys_oss_config:*
--    DEL sys_oss:default_config
--    exit
--
-- 2. 重启后台服务
--
-- 3. 测试上传接口
-- ============================================
