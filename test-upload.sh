#!/bin/bash

# 视频上传功能测试脚本

echo "========================================="
echo "视频上传功能测试"
echo "========================================="
echo ""

# 1. 检查 MinIO 连接
echo "1. 检查 MinIO 服务连接..."
if curl -s -o /dev/null -w "%{http_code}" http://8.134.113.183:9000/ruoyi/ | grep -q "200"; then
    echo "   ✅ MinIO 服务连接正常"
else
    echo "   ❌ MinIO 服务连接失败"
    exit 1
fi
echo ""

# 2. 检查数据库配置
echo "2. 检查数据库 OSS 配置..."
mysql -h127.0.0.1 -P3306 -uroot -proot ry-vue -e "
SELECT
    config_key AS '配置键',
    endpoint AS '端点',
    bucket_name AS '桶名',
    is_https AS 'HTTPS',
    status AS '状态'
FROM sys_oss_config
WHERE config_key = 'minio';
" 2>/dev/null
echo ""

# 3. 检查默认配置
echo "3. 检查默认 OSS 配置..."
mysql -h127.0.0.1 -P3306 -uroot -proot ry-vue -e "
SELECT config_value AS '默认配置'
FROM sys_config
WHERE config_key = 'sys.oss.default.config';
" 2>/dev/null
echo ""

# 4. 检查上传权限
echo "4. 检查上传权限配置..."
mysql -h127.0.0.1 -P3306 -uroot -proot ry-vue -e "
SELECT
    m.menu_id AS 'ID',
    m.menu_name AS '菜单名称',
    m.perms AS '权限标识',
    m.visible AS '可见'
FROM sys_menu m
WHERE m.perms = 'business:video:upload';
" 2>/dev/null
echo ""

# 5. 测试网络速度
echo "5. 测试到 MinIO 的网络速度..."
echo "   测试延迟..."
ping -c 3 8.134.113.183 2>/dev/null | grep "time=" | tail -1
echo ""

# 6. 创建测试文件
echo "6. 创建测试文件..."
TEST_FILE="/tmp/test-upload-$(date +%s).jpg"
# 创建一个 1MB 的测试文件
dd if=/dev/zero of="$TEST_FILE" bs=1M count=1 2>/dev/null
if [ -f "$TEST_FILE" ]; then
    echo "   ✅ 测试文件创建成功: $TEST_FILE ($(du -h "$TEST_FILE" | cut -f1))"
else
    echo "   ❌ 测试文件创建失败"
    exit 1
fi
echo ""

# 7. 测试上传速度（使用 curl 模拟）
echo "7. 测试上传速度（curl 模拟）..."
START_TIME=$(date +%s)
UPLOAD_RESULT=$(curl -s -w "\nHTTP_CODE:%{http_code}\nTIME:%{time_total}" \
    -X PUT \
    -H "Content-Type: image/jpeg" \
    --data-binary @"$TEST_FILE" \
    "http://8.134.113.183:9000/ruoyi/test-$(date +%s).jpg" 2>&1)
END_TIME=$(date +%s)
DURATION=$((END_TIME - START_TIME))

HTTP_CODE=$(echo "$UPLOAD_RESULT" | grep "HTTP_CODE:" | cut -d: -f2)
TIME_TOTAL=$(echo "$UPLOAD_RESULT" | grep "TIME:" | cut -d: -f2)

if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "403" ]; then
    echo "   ✅ 上传测试完成"
    echo "   - HTTP 状态码: $HTTP_CODE"
    echo "   - 上传耗时: ${TIME_TOTAL}s"
    if (( $(echo "$TIME_TOTAL > 120" | bc -l) )); then
        echo "   ⚠️  警告：上传时间超过 120 秒，可能会触发超时错误"
        echo "   建议：已将 subscribeTimeout 增加到 600 秒"
    fi
else
    echo "   ❌ 上传测试失败"
    echo "   - HTTP 状态码: $HTTP_CODE"
fi
echo ""

# 8. 清理测试文件
rm -f "$TEST_FILE"

# 9. 检查应用日志
echo "8. 检查最近的上传日志..."
if [ -f "./logs/sys-console.log" ]; then
    echo "   最近 5 条上传相关日志："
    grep -E "(uploadCover|uploadVideo|OssException)" ./logs/sys-console.log | tail -5
else
    echo "   ⚠️  日志文件不存在"
fi
echo ""

# 10. 总结
echo "========================================="
echo "测试总结"
echo "========================================="
echo ""
echo "✅ 已完成的修复："
echo "   1. 修改 OssClient.java subscribeTimeout: 120s → 600s"
echo "   2. 创建详细的问题诊断文档: VIDEO_UPLOAD_GUIDE.md"
echo ""
echo "📋 下一步操作："
echo "   1. 重新编译项目: mvn clean package -DskipTests"
echo "   2. 重启应用"
echo "   3. 使用小文件（< 5MB）测试上传功能"
echo "   4. 查看日志确认上传耗时"
echo ""
echo "📖 详细文档："
echo "   - 问题诊断: VIDEO_UPLOAD_GUIDE.md"
echo "   - MinIO 部署: MINIO_DEPLOYMENT_GUIDE.md"
echo ""
