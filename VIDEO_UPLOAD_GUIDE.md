# 视频上传问题诊断与解决方案

## 问题现象

上传视频或封面图片时报错：
```
org.dromara.common.oss.exception.OssException: 上传文件失败，请检查配置信息:[subscription has been cancelled.]
```

## 问题原因

根据日志分析，发现上传操作耗时超过 120 秒：
```
[PLUS]结束请求 => URL[POST /business/video/uploadCover],耗时:[123167]毫秒
```

而 OssClient 中设置的 `subscribeTimeout` 为 120 秒：
```java
BlockingInputStreamAsyncRequestBody body = BlockingInputStreamAsyncRequestBody.builder()
    .contentLength(length)
    .subscribeTimeout(Duration.ofSeconds(120))  // 120秒超时
    .build();
```

当上传时间超过 120 秒时，AWS S3 SDK 会取消异步操作，抛出 "subscription has been cancelled" 错误。

## 根本原因分析

1. **网络速度慢**：从应用服务器到 MinIO 服务器（8.134.113.183）的网络速度较慢
2. **文件较大**：视频文件或图片文件较大，上传时间较长
3. **MinIO 服务器性能**：MinIO 服务器可能存在性能瓶颈

## 解决方案

### 方案 1：修改 OssClient 超时配置（推荐）

修改 `ruoyi-common-oss/src/main/java/org/dromara/common/oss/core/OssClient.java` 文件：

```java
// 原代码（line 192-195）
BlockingInputStreamAsyncRequestBody body = BlockingInputStreamAsyncRequestBody.builder()
    .contentLength(length)
    .subscribeTimeout(Duration.ofSeconds(120))  // 原来是 120 秒
    .build();

// 修改为（增加到 600 秒 = 10 分钟）
BlockingInputStreamAsyncRequestBody body = BlockingInputStreamAsyncRequestBody.builder()
    .contentLength(length)
    .subscribeTimeout(Duration.ofSeconds(600))  // 改为 600 秒
    .build();
```

**修改步骤**：
1. 打开文件：`ruoyi-common-oss/src/main/java/org/dromara/common/oss/core/OssClient.java`
2. 找到 line 194：`.subscribeTimeout(Duration.ofSeconds(120))`
3. 修改为：`.subscribeTimeout(Duration.ofSeconds(600))`
4. 重新编译并启动应用

### 方案 2：优化网络连接

#### 2.1 检查网络速度

```bash
# 测试从应用服务器到 MinIO 服务器的网络速度
ping 8.134.113.183

# 测试带宽
curl -o /dev/null -w "Speed: %{speed_download} bytes/sec\n" http://8.134.113.183:9000/ruoyi/
```

#### 2.2 优化方案

- **方案 A**：将 MinIO 部署在与应用服务器相同的内网环境
- **方案 B**：使用更快的网络连接（如专线、VPN）
- **方案 C**：将 MinIO 部署在应用服务器本地（Docker）

### 方案 3：限制文件大小

修改 `VideoServiceImpl.java` 中的文件大小限制：

```java
// 当前配置
private static final long MAX_VIDEO_SIZE = 500 * 1024 * 1024;  // 500MB
private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;   // 10MB

// 建议修改为（根据网络速度调整）
private static final long MAX_VIDEO_SIZE = 100 * 1024 * 1024;  // 100MB
private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;    // 5MB
```

### 方案 4：使用分片上传（大文件）

对于大文件（如视频），建议使用分片上传：

```java
// 在 OssClient 中添加分片上传方法
public UploadResult uploadLargeFile(InputStream inputStream, String key, Long length, String contentType) {
    try {
        // 使用 S3TransferManager 的分片上传
        FileUpload upload = transferManager.uploadFile(
            x -> x.source(tempFile)
                .putObjectRequest(
                    y -> y.bucket(properties.getBucketName())
                        .key(key)
                        .contentType(contentType)
                        .build()
                )
                .addTransferListener(LoggingTransferListener.create())
        );

        CompletedFileUpload result = upload.completionFuture().join();
        return UploadResult.builder()
            .url(getUrl() + StringUtils.SLASH + key)
            .filename(key)
            .eTag(result.response().eTag())
            .build();
    } catch (Exception e) {
        throw new OssException("上传文件失败：" + e.getMessage());
    }
}
```

## 临时解决方案（快速测试）

如果只是为了测试功能，可以：

1. **使用小文件测试**：上传小于 1MB 的图片进行测试
2. **本地部署 MinIO**：在应用服务器本地部署 MinIO，避免网络延迟

```bash
# 在应用服务器本地启动 MinIO
docker run -d \
  --name minio-local \
  -p 9000:9000 \
  -p 9001:9001 \
  -e MINIO_ROOT_USER=ruoyi \
  -e MINIO_ROOT_PASSWORD=ruoyi123 \
  minio/minio server /data --console-address ":9001"

# 修改数据库配置
UPDATE sys_oss_config
SET endpoint = '127.0.0.1:9000'
WHERE config_key = 'minio';
```

## 验证步骤

修改完成后，按以下步骤验证：

1. **重启应用**
   ```bash
   # 停止应用
   # 重新编译
   mvn clean package -DskipTests
   # 启动应用
   ```

2. **测试上传小文件**
   - 上传一个 100KB 的图片
   - 检查是否成功

3. **测试上传大文件**
   - 上传一个 10MB 的图片
   - 检查是否成功

4. **查看日志**
   ```bash
   tail -f ./logs/sys-console.log | grep -E "(uploadCover|OssException|耗时)"
   ```

## 推荐配置

根据网络环境选择合适的配置：

| 网络环境 | subscribeTimeout | MAX_VIDEO_SIZE | MAX_IMAGE_SIZE |
|---------|------------------|----------------|----------------|
| 本地网络 | 120秒 | 500MB | 10MB |
| 同城内网 | 300秒 | 200MB | 10MB |
| 跨地域公网 | 600秒 | 100MB | 5MB |
| 国际网络 | 900秒 | 50MB | 2MB |

## 监控建议

添加上传耗时监控：

```java
@Override
public String uploadCover(MultipartFile file) {
    long startTime = System.currentTimeMillis();
    try {
        // ... 上传逻辑 ...
        UploadResult uploadResult = storage.uploadSuffix(file.getBytes(), suffix, contentType);

        long duration = System.currentTimeMillis() - startTime;
        log.info("封面上传成功，文件大小: {} bytes, 耗时: {} ms", file.getSize(), duration);

        return uploadResult.getUrl();
    } catch (Exception e) {
        long duration = System.currentTimeMillis() - startTime;
        log.error("封面上传失败，文件大小: {} bytes, 耗时: {} ms, 错误: {}",
            file.getSize(), duration, e.getMessage());
        throw new ServiceException("封面上传失败：" + e.getMessage());
    }
}
```

## 常见问题

### Q1: 修改超时时间后仍然失败？

**A**: 检查以下几点：
1. 是否重新编译了项目
2. 是否重启了应用
3. 网络是否真的太慢（使用 curl 测试）
4. MinIO 服务是否正常运行

### Q2: 如何判断是网络问题还是配置问题？

**A**: 使用 curl 测试上传速度：
```bash
# 创建一个 10MB 的测试文件
dd if=/dev/zero of=test.dat bs=1M count=10

# 测试上传速度
time curl -X PUT \
  -H "Host: 8.134.113.183:9000" \
  -H "Content-Type: application/octet-stream" \
  --data-binary @test.dat \
  "http://8.134.113.183:9000/ruoyi/test.dat"
```

如果 curl 上传也很慢（超过 60 秒），说明是网络问题。

### Q3: 生产环境如何配置？

**A**: 生产环境建议：
1. 使用 CDN 加速
2. MinIO 部署在内网
3. 使用对象存储服务（阿里云 OSS、腾讯云 COS）
4. 配置合理的文件大小限制
5. 添加上传进度提示

## 总结

**立即可行的解决方案**：
1. ✅ 修改 `OssClient.java` 中的 `subscribeTimeout` 从 120 秒改为 600 秒
2. ✅ 限制上传文件大小（视频 100MB，图片 5MB）
3. ✅ 使用小文件测试功能

**长期优化方案**：
1. 优化网络环境（内网部署或使用 CDN）
2. 实现分片上传（大文件）
3. 添加上传进度监控
4. 使用专业的对象存储服务
