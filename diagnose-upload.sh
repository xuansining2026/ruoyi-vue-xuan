#!/bin/bash

echo "=========================================="
echo "视频上传功能诊断脚本"
echo "=========================================="
echo ""

# 1. 检查 MinIO 连接
echo "1. 检查 MinIO 服务连接..."
if curl -s -o /dev/null -w "%{http_code}" http://8.134.113.183:9000/minio/health/live | grep -q "200"; then
    echo "   ✅ MinIO 服务正常运行"
else
    echo "   ❌ MinIO 服务无法访问"
    echo "   请检查："
    echo "   - MinIO 是否启动：docker ps | grep minio"
    echo "   - 防火墙是否开放 9000 端口"
fi
echo ""

# 2. 检查数据库配置
echo "2. 检查数据库 OSS 配置..."
mysql -h127.0.0.1 -P3306 -uroot -proot ry-vue -e "
SELECT
    CASE
        WHEN status = '1' THEN '✅ 已启用'
        ELSE '❌ 未启用'
    END as status_check,
    config_key,
    endpoint,
    bucket_name,
    access_key
FROM sys_oss_config
WHERE config_key = 'minio';
" 2>/dev/null
echo ""

# 3. 检查默认配置
echo "3. 检查默认 OSS 配置..."
mysql -h127.0.0.1 -P3306 -uroot -proot ry-vue -e "
SELECT
    CASE
        WHEN config_value = 'minio' THEN '✅ 已设置为 minio'
        ELSE '❌ 未设置为 minio'
    END as default_check,
    config_value
FROM sys_config
WHERE config_key = 'sys.oss.default.config';
" 2>/dev/null
echo ""

# 4. 检查 Redis 连接
echo "4. 检查 Redis 服务..."
if redis-cli ping > /dev/null 2>&1; then
    echo "   ✅ Redis 服务正常"
    echo "   清除 OSS 配置缓存..."
    redis-cli DEL "sys_oss_config:*" > /dev/null 2>&1
    redis-cli DEL "sys_oss:default_config" > /dev/null 2>&1
    echo "   ✅ 缓存已清除"
else
    echo "   ❌ Redis 服务无法访问"
fi
echo ""

# 5. 检查权限配置
echo "5. 检查上传权限配置..."
mysql -h127.0.0.1 -P3306 -uroot -proot ry-vue -e "
SELECT
    menu_id,
    menu_name,
    perms,
    CASE
        WHEN status = '0' THEN '✅ 已启用'
        ELSE '❌ 未启用'
    END as status
FROM sys_menu
WHERE perms LIKE '%video:upload%';
" 2>/dev/null
echo ""

# 6. 测试 MinIO 桶访问
echo "6. 测试 MinIO 桶访问..."
if curl -s -o /dev/null -w "%{http_code}" http://8.134.113.183:9000/ruoyi/ | grep -q "200\|403"; then
    echo "   ✅ 桶 'ruoyi' 可访问"
else
    echo "   ❌ 桶 'ruoyi' 不存在或无法访问"
    echo "   请在 MinIO 控制台创建桶：http://8.134.113.183:9001"
fi
echo ""

echo "=========================================="
echo "诊断完成！"
echo "=========================================="
echo ""
echo "如果所有检查都通过，请："
echo "1. 重启后台服务"
echo "2. 查看启动日志是否有错误"
echo "3. 测试上传接口"
echo ""
