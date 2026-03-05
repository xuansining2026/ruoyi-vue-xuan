# MinIO 对象存储部署与配置指南

## 一、MinIO 服务器部署

### 方式一：Docker 部署（推荐）

#### 1. 拉取 MinIO 镜像

```bash
docker pull minio/minio:latest
```

#### 2. 创建数据目录

```bash
mkdir -p /data/minio/data
mkdir -p /data/minio/config
```

#### 3. 启动 MinIO 容器

```bash
docker run -d \
  --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e "MINIO_ROOT_USER=ruoyi" \
  -e "MINIO_ROOT_PASSWORD=ruoyi123" \
  -v /data/minio/data:/data \
  -v /data/minio/config:/root/.minio \
  minio/minio server /data --console-address ":9001"
```

**参数说明**:
- `-p 9000:9000` - API 端口
- `-p 9001:9001` - Web 控制台端口
- `MINIO_ROOT_USER` - 管理员用户名（对应 access_key）
- `MINIO_ROOT_PASSWORD` - 管理员密码（对应 secret_key）
- `/data/minio/data` - 数据存储目录
- `/data/minio/config` - 配置文件目录

#### 4. 验证服务

```bash
# 查看容器状态
docker ps | grep minio

# 查看日志
docker logs minio
```

访问 MinIO 控制台：`http://your-server-ip:9001`

### 方式二：直接安装

#### Linux 系统

```bash
# 下载 MinIO
wget https://dl.min.io/server/minio/release/linux-amd64/minio
chmod +x minio

# 启动 MinIO
export MINIO_ROOT_USER=ruoyi
export MINIO_ROOT_PASSWORD=ruoyi123
./minio server /data --console-address ":9001"
```

#### Windows 系统

```powershell
# 下载 minio.exe
# https://dl.min.io/server/minio/release/windows-amd64/minio.exe

# 设置环境变量
$env:MINIO_ROOT_USER="ruoyi"
$env:MINIO_ROOT_PASSWORD="ruoyi123"

# 启动 MinIO
.\minio.exe server D:\data --console-address ":9001"
```

---

## 二、MinIO 配置

### 1. 登录 MinIO 控制台

访问：`http://your-server-ip:9001`

- **用户名**: `ruoyi`
- **密码**: `ruoyi123`

### 2. 创建存储桶（Bucket）

1. 点击左侧菜单 **Buckets**
2. 点击 **Create Bucket**
3. 输入桶名称：`ruoyi`
4. 点击 **Create Bucket**

### 3. 设置桶访问策略

#### 方式一：通过控制台设置

1. 进入 `ruoyi` 桶
2. 点击 **Access** 标签
3. 选择 **Public** 或 **Custom**
4. 保存设置

#### 方式二：通过 mc 命令行工具

```bash
# 安装 mc 工具
wget https://dl.min.io/client/mc/release/linux-amd64/mc
chmod +x mc

# 配置别名
./mc alias set myminio http://your-server-ip:9000 ruoyi ruoyi123

# 设置公开读取策略
./mc anonymous set download myminio/ruoyi

# 或设置完全公开
./mc anonymous set public myminio/ruoyi
```

### 4. 创建访问密钥（可选）

如果不想使用 root 账号，可以创建专用的访问密钥：

1. 点击左侧菜单 **Access Keys**
2. 点击 **Create access key**
3. 记录生成的 **Access Key** 和 **Secret Key**
4. 在后台系统中使用这个密钥

---

## 三、后台系统配置

### 方式一：通过数据库直接配置

#### 1. 更新现有 MinIO 配置

```sql
-- 更新 MinIO 配置（替换为你的服务器地址）
UPDATE sys_oss_config
SET
    endpoint = 'your-server-ip:9000',  -- 替换为你的服务器 IP
    access_key = 'ruoyi',
    secret_key = 'ruoyi123',
    bucket_name = 'ruoyi',
    prefix = 'videos/',                -- 文件前缀
    is_https = 'N',                    -- 是否使用 HTTPS
    access_policy = '1',               -- 1=公开访问
    status = '1'                       -- 1=启用
WHERE config_key = 'minio';

-- 设置 MinIO 为默认配置
DELETE FROM sys_config WHERE config_key = 'sys.oss.default.config';
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark)
VALUES ('默认OSS配置', 'sys.oss.default.config', 'minio', 'Y', 1, NOW(), '默认使用的OSS配置键');
```

#### 2. 清除 Redis 缓存

```bash
# 连接 Redis
redis-cli

# 清除 OSS 配置缓存
DEL sys_oss_config:*
DEL sys_oss:default_config

# 退出
exit
```

### 方式二：通过后台界面配置

#### 1. 显示 OSS 配置菜单

我已经帮你显示了 OSS 配置菜单，重新登录后可以看到。

#### 2. 配置 MinIO

1. 登录后台系统
2. 进入 **系统管理 → 文件配置管理**
3. 找到 MinIO 配置，点击 **修改**
4. 填写配置信息：

| 配置项 | 值 | 说明 |
|--------|-----|------|
| 配置标识 | `minio` | 不要修改 |
| Access Key | `ruoyi` | MinIO 用户名 |
| Secret Key | `ruoyi123` | MinIO 密码 |
| 存储桶名称 | `ruoyi` | 桶名称 |
| 访问端点 | `your-server-ip:9000` | 替换为你的服务器 IP |
| 自定义域名 | 留空 | 如果有 CDN 可填写 |
| 路径前缀 | `videos/` | 文件存储前缀 |
| 是否HTTPS | `否` | 开发环境使用 HTTP |
| 区域 | 留空 | MinIO 不需要 |
| 访问策略 | `公开` | 1=公开访问 |
| 状态 | `启用` | 启用此配置 |

5. 点击 **确定** 保存

#### 3. 设置为默认配置

1. 进入 **系统管理 → 参数设置**
2. 搜索 `sys.oss.default.config`
3. 如果不存在，点击 **新增**：
   - 参数名称：`默认OSS配置`
   - 参数键名：`sys.oss.default.config`
   - 参数键值：`minio`
   - 系统内置：`是`
4. 如果存在，修改参数键值为 `minio`

---

## 四、测试验证

### 1. 测试上传

使用 Postman 或前端测试上传接口：

```bash
POST http://localhost:8080/business/video/uploadCover
Content-Type: multipart/form-data
Authorization: Bearer {your-token}
clientid: e5cd7e4891bf95d1d19206ce24a7b32e
tenant-id: 000000

file: [选择一个图片文件]
```

### 2. 验证文件

上传成功后，访问返回的 URL：

```
http://your-server-ip:9000/ruoyi/videos/2024/03/05/uuid.jpg
```

### 3. 查看 MinIO 控制台

1. 访问 `http://your-server-ip:9001`
2. 登录后进入 `ruoyi` 桶
3. 查看 `videos/` 目录下的文件

---

## 五、常见问题

### Q1: 无法访问 MinIO 服务

**解决方案**:
```bash
# 检查防火墙
sudo firewall-cmd --zone=public --add-port=9000/tcp --permanent
sudo firewall-cmd --zone=public --add-port=9001/tcp --permanent
sudo firewall-cmd --reload

# 或使用 iptables
sudo iptables -A INPUT -p tcp --dport 9000 -j ACCEPT
sudo iptables -A INPUT -p tcp --dport 9001 -j ACCEPT
```

### Q2: 上传失败：Access Denied

**解决方案**:
1. 检查 Access Key 和 Secret Key 是否正确
2. 检查桶访问策略是否设置为公开
3. 检查桶是否存在

### Q3: 文件上传成功但无法访问

**解决方案**:
```bash
# 设置桶为公开访问
./mc anonymous set download myminio/ruoyi
```

### Q4: Docker 容器重启后数据丢失

**解决方案**:
确保使用了 `-v` 参数挂载数据目录：
```bash
-v /data/minio/data:/data
```

### Q5: 端口冲突

**解决方案**:
修改端口映射：
```bash
-p 19000:9000 \
-p 19001:9001 \
```

然后更新后台配置中的 endpoint 为 `your-server-ip:19000`

---

## 六、生产环境建议

### 1. 使用 HTTPS

```bash
# 生成自签名证书（测试用）
openssl req -new -newkey rsa:4096 -days 3650 -nodes -x509 \
  -subj "/C=CN/ST=Beijing/L=Beijing/O=Company/CN=minio.example.com" \
  -keyout /data/minio/certs/private.key \
  -out /data/minio/certs/public.crt

# 启动 MinIO 时挂载证书
docker run -d \
  --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e "MINIO_ROOT_USER=ruoyi" \
  -e "MINIO_ROOT_PASSWORD=ruoyi123" \
  -v /data/minio/data:/data \
  -v /data/minio/certs:/root/.minio/certs \
  minio/minio server /data --console-address ":9001"
```

### 2. 配置 Nginx 反向代理

```nginx
server {
    listen 80;
    server_name minio.example.com;

    location / {
        proxy_pass http://127.0.0.1:9000;
        proxy_set_header Host $http_host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # 支持大文件上传
        client_max_body_size 500M;
    }
}
```

### 3. 使用专用访问密钥

不要使用 root 账号，创建专用的访问密钥。

### 4. 定期备份

```bash
# 备份 MinIO 数据
tar -czf minio-backup-$(date +%Y%m%d).tar.gz /data/minio/data
```

### 5. 监控和日志

```bash
# 查看 MinIO 日志
docker logs -f minio

# 监控存储使用情况
./mc admin info myminio
```

---

## 七、快速配置脚本

### 一键配置脚本（Linux）

```bash
#!/bin/bash

# 配置变量
SERVER_IP="your-server-ip"  # 替换为你的服务器 IP
MINIO_USER="ruoyi"
MINIO_PASSWORD="ruoyi123"
BUCKET_NAME="ruoyi"

# 1. 启动 MinIO
docker run -d \
  --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e "MINIO_ROOT_USER=${MINIO_USER}" \
  -e "MINIO_ROOT_PASSWORD=${MINIO_PASSWORD}" \
  -v /data/minio/data:/data \
  minio/minio server /data --console-address ":9001"

# 2. 等待 MinIO 启动
sleep 10

# 3. 安装 mc 工具
wget https://dl.min.io/client/mc/release/linux-amd64/mc
chmod +x mc

# 4. 配置 mc
./mc alias set myminio http://${SERVER_IP}:9000 ${MINIO_USER} ${MINIO_PASSWORD}

# 5. 创建桶
./mc mb myminio/${BUCKET_NAME}

# 6. 设置公开访问
./mc anonymous set download myminio/${BUCKET_NAME}

echo "MinIO 部署完成！"
echo "控制台地址: http://${SERVER_IP}:9001"
echo "API 地址: http://${SERVER_IP}:9000"
echo "用户名: ${MINIO_USER}"
echo "密码: ${MINIO_PASSWORD}"
```

### 数据库配置脚本

```sql
-- 更新 MinIO 配置
UPDATE sys_oss_config
SET
    endpoint = 'your-server-ip:9000',  -- 替换为你的服务器 IP
    access_key = 'ruoyi',
    secret_key = 'ruoyi123',
    bucket_name = 'ruoyi',
    prefix = 'videos/',
    is_https = 'N',
    access_policy = '1',
    status = '1'
WHERE config_key = 'minio';

-- 设置为默认配置
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark)
VALUES ('默认OSS配置', 'sys.oss.default.config', 'minio', 'Y', 1, NOW(), '默认使用的OSS配置键')
ON DUPLICATE KEY UPDATE config_value = 'minio';
```

---

## 八、配置检查清单

部署完成后，请检查以下项目：

- [ ] MinIO 服务已启动（`docker ps` 或进程检查）
- [ ] 端口 9000 和 9001 可访问
- [ ] 可以登录 MinIO 控制台（http://your-server-ip:9001）
- [ ] 存储桶 `ruoyi` 已创建
- [ ] 桶访问策略设置为公开
- [ ] 后台系统中 MinIO 配置已更新
- [ ] MinIO 配置状态为"启用"
- [ ] 已设置为默认 OSS 配置
- [ ] Redis 缓存已清除
- [ ] 测试上传接口成功
- [ ] 可以访问上传的文件 URL

---

**部署完成后，记得重启后台服务以加载新配置！**

```bash
# 重启后台服务
cd ruoyi-admin
mvn spring-boot:run
```
