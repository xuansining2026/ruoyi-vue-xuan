# 前端视频上传功能实现说明

## 修改内容总结

### 1. 后端超时配置修改

**文件**: `ruoyi-common-oss/src/main/java/org/dromara/common/oss/core/OssClient.java`

- 修改 `subscribeTimeout` 从 600 秒改为 **300 秒（5 分钟）**
- 位置: Line 194

```java
// 设置超时时间为 300 秒（5 分钟）
.subscribeTimeout(Duration.ofSeconds(300))
```

### 2. 前端 API 接口添加

**文件**: `plus-ui-ts/src/api/business/video/index.ts`

添加了两个上传接口：

```typescript
/**
 * 上传视频文件
 * @param file 视频文件
 */
export const uploadVideo = (file: File) => {
  const formData = new FormData();
  formData.append('file', file);
  return request({
    url: '/business/video/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 300000 // 5分钟超时
  });
};

/**
 * 上传视频封面
 * @param file 封面图片文件
 */
export const uploadCover = (file: File): AxiosPromise<string> => {
  const formData = new FormData();
  formData.append('file', file);
  return request({
    url: '/business/video/uploadCover',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
};
```

### 3. 前端页面功能增强

**文件**: `plus-ui-ts/src/views/business/video/index.vue`

#### 3.1 添加的功能

1. **视频封面上传**
   - 支持拖拽上传
   - 支持图片预览
   - 支持手动输入 URL
   - 文件类型限制：JPG、PNG、GIF、WEBP
   - 文件大小限制：10MB

2. **视频文件上传**
   - 支持选择本地视频文件
   - 支持视频预览
   - 支持手动输入 URL
   - 文件类型限制：MP4、AVI、MOV、WMV、FLV、MKV
   - 文件大小限制：500MB
   - 显示上传进度条

#### 3.2 新增的变量和引用

```typescript
import { Plus } from '@element-plus/icons-vue';
import { uploadVideo, uploadCover } from '@/api/business/video';

// 上传相关状态
const uploading = ref(false);
const uploadProgress = ref(0);
let videoFile: File | null = null;
let coverFile: File | null = null;

const videoUploadRef = ref();
const coverUploadRef = ref();
```

#### 3.3 新增的处理函数

```typescript
// 视频文件处理
handleVideoChange()      // 视频文件选择
handleVideoRemove()      // 视频文件移除
beforeVideoUpload()      // 视频上传前校验

// 封面文件处理
handleCoverChange()      // 封面文件选择
handleCoverRemove()      // 封面文件移除
beforeCoverUpload()      // 封面上传前校验
```

#### 3.4 修改的函数

**submitForm()** - 提交表单时的上传逻辑：

```typescript
1. 如果选择了封面文件 → 上传封面 → 获取 URL
2. 如果选择了视频文件 → 上传视频 → 获取 URL 和时长
3. 提交表单数据到后端保存
4. 清理上传状态
```

**reset()** - 重置表单时清理上传状态：

```typescript
- 清空文件引用
- 重置上传进度
- 清空上传组件的文件列表
```

## 使用说明

### 新增视频流程

1. 点击"新增"按钮
2. 填写视频标题
3. **上传封面**（可选）：
   - 点击上传区域选择图片
   - 或直接输入封面 URL
4. **上传视频**：
   - 点击"选择视频文件"按钮
   - 或直接输入视频 URL
5. 选择视频类型
6. 填写其他信息
7. 点击"确定"提交

### 上传过程

- 封面上传：显示"正在上传封面..."
- 视频上传：显示"正在上传视频，请稍候..."
- 显示上传进度条（0% → 30% → 80% → 100%）
- 上传成功后自动填充 URL 和时长

### 文件限制

| 类型 | 格式 | 大小限制 |
|------|------|---------|
| 封面 | JPG、PNG、GIF、WEBP | 10MB |
| 视频 | MP4、AVI、MOV、WMV、FLV、MKV | 500MB |

### 超时设置

- 后端 OSS 上传超时：**5 分钟**
- 前端 API 请求超时：**5 分钟**

## 功能特性

### 1. 灵活的上传方式

- ✅ 本地文件上传（推荐）
- ✅ 手动输入 URL（适用于已有资源）

### 2. 完善的校验机制

- ✅ 文件类型校验（前端 + 后端）
- ✅ 文件大小校验（前端 + 后端）
- ✅ 必填字段校验

### 3. 友好的用户体验

- ✅ 上传进度提示
- ✅ 实时消息提示
- ✅ 视频预览功能
- ✅ 封面预览功能
- ✅ 错误提示

### 4. 自动数据填充

- ✅ 上传成功后自动填充视频 URL
- ✅ 自动填充视频时长（后端计算）
- ✅ 自动填充封面 URL

## 测试步骤

### 1. 重新编译后端

```bash
cd ruoyi-vue-plus-ai-engineering-dev
mvn clean package -DskipTests
```

### 2. 重启后端应用

### 3. 启动前端项目

```bash
cd plus-ui-ts
npm run dev
```

### 4. 测试上传功能

1. 访问视频管理页面
2. 点击"新增"按钮
3. 上传一个小图片作为封面（< 5MB）
4. 上传一个小视频文件（< 50MB）
5. 填写其他必填信息
6. 提交表单
7. 检查是否成功保存

### 5. 验证数据

- 检查视频列表是否显示新记录
- 检查封面是否正确显示
- 检查视频时长是否正确
- 点击查看详情，确认所有信息

## 常见问题

### Q1: 上传超时怎么办？

**A**:
- 检查网络连接
- 尝试上传更小的文件
- 检查 MinIO 服务是否正常运行
- 查看后端日志确认错误原因

### Q2: 上传后视频无法播放？

**A**:
- 检查视频格式是否支持
- 检查 MinIO 桶权限是否为公开
- 检查视频 URL 是否可访问
- 尝试在浏览器直接访问视频 URL

### Q3: 封面不显示？

**A**:
- 检查图片格式是否支持
- 检查图片 URL 是否可访问
- 检查 MinIO 桶权限
- 查看浏览器控制台是否有跨域错误

### Q4: 上传进度卡住不动？

**A**:
- 检查网络连接
- 检查文件大小是否超限
- 查看后端日志
- 尝试刷新页面重新上传

## 性能优化建议

### 1. 文件大小限制

根据实际网络环境调整：

```typescript
// 开发环境（本地网络）
视频: 500MB
封面: 10MB

// 生产环境（公网）
视频: 100MB
封面: 5MB
```

### 2. 上传超时设置

根据网络速度调整：

| 网络环境 | 建议超时 |
|---------|---------|
| 本地网络 | 2 分钟 |
| 同城内网 | 5 分钟 |
| 跨地域公网 | 10 分钟 |

### 3. 分片上传

对于大文件（> 100MB），建议实现分片上传：

- 提高上传成功率
- 支持断点续传
- 减少内存占用

## 后续优化方向

1. **分片上传**：支持大文件分片上传
2. **断点续传**：上传失败后可以继续
3. **批量上传**：一次上传多个视频
4. **视频转码**：自动转换为标准格式
5. **缩略图生成**：自动生成视频缩略图
6. **上传队列**：支持队列管理多个上传任务
7. **拖拽上传**：支持拖拽文件到页面上传

## 相关文档

- [MinIO 部署指南](./MINIO_DEPLOYMENT_GUIDE.md)
- [视频上传问题诊断](./VIDEO_UPLOAD_GUIDE.md)
- [后端 API 文档](./ruoyi-modules/ruoyi-business/src/main/java/org/dromara/business/controller/VideoController.java)
