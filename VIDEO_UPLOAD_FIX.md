# 视频上传表单验证问题修复说明

## 问题描述

用户选择文件上传图片和视频后，前端依然提示"请输入 URL"。

## 问题原因

1. **表单验证规则过于严格**
   - `videoCover` 和 `videoUrl` 字段设置为必填
   - 验证触发时机为 `blur`（失去焦点时）
   - 用户选择文件后，在上传完成之前，输入框失去焦点就会触发验证错误

2. **验证时机不合理**
   - 文件上传是异步操作，需要时间
   - 但表单验证在上传之前就触发了
   - 导致即使选择了文件，也会提示必须输入 URL

## 解决方案

### 1. 移除字段级别的必填验证

**修改前**：
```typescript
rules: {
  videoTitle: [{ required: true, message: '视频标题不能为空', trigger: 'blur' }],
  videoCover: [{ required: true, message: '视频封面不能为空', trigger: 'blur' }],  // ❌ 移除
  videoUrl: [{ required: true, message: '视频URL不能为空', trigger: 'blur' }],      // ❌ 移除
  videoType: [{ required: true, message: '视频类型不能为空', trigger: 'change' }],
  videoDuration: [{ required: true, message: '视频时长不能为空', trigger: 'blur' }]  // ❌ 移除
}
```

**修改后**：
```typescript
rules: {
  videoTitle: [{ required: true, message: '视频标题不能为空', trigger: 'blur' }],
  videoType: [{ required: true, message: '视频类型不能为空', trigger: 'change' }]
}
```

### 2. 在提交时手动验证

在 `submitForm()` 函数中，上传完成后手动验证必填字段：

```typescript
// 1. 上传封面（如果有选择文件）
if (coverFile) {
  const coverRes = await uploadCover(coverFile);
  form.value.videoCover = coverRes.data;
}

// 2. 上传视频（如果有选择文件）
if (videoFile) {
  const videoRes = await uploadVideo(videoFile);
  form.value.videoUrl = videoRes.data.videoUrl;
  form.value.videoDuration = videoRes.data.videoDuration;
}

// 3. 验证必填字段
if (!form.value.videoCover) {
  proxy?.$modal.msgError('请上传视频封面或输入封面URL');
  return;
}
if (!form.value.videoUrl) {
  proxy?.$modal.msgError('请上传视频文件或输入视频URL');
  return;
}

// 4. 提交表单数据
```

### 3. 优化 UI 提示

**修改前**：
```html
<el-input v-model="form.videoCover" placeholder="或直接输入视频封面URL" />
<el-input v-model="form.videoUrl" placeholder="或直接输入视频URL" />
```

**修改后**：
```html
<el-input v-model="form.videoCover" placeholder="或直接输入封面URL（可选）" clearable />
<el-input v-model="form.videoUrl" placeholder="或直接输入视频URL（可选）" clearable />
```

添加了：
- "（可选）"提示，明确告知用户可以不填
- `clearable` 属性，方便清空输入

## 修改的文件

### 文件：`plus-ui-ts/src/views/business/video/index.vue`

#### 修改 1：简化表单验证规则（Line 316-322）

```typescript
// 只保留必填的基础字段验证
rules: {
  videoTitle: [{ required: true, message: '视频标题不能为空', trigger: 'blur' }],
  videoType: [{ required: true, message: '视频类型不能为空', trigger: 'change' }]
}
```

#### 修改 2：提交时手动验证（submitForm 函数）

```typescript
// 上传完成后验证
if (!form.value.videoCover) {
  proxy?.$modal.msgError('请上传视频封面或输入封面URL');
  return;
}
if (!form.value.videoUrl) {
  proxy?.$modal.msgError('请上传视频文件或输入视频URL');
  return;
}
```

#### 修改 3：优化输入框提示

```html
<!-- 封面 URL 输入框 -->
<el-input
  v-model="form.videoCover"
  placeholder="或直接输入封面URL（可选）"
  clearable
/>

<!-- 视频 URL 输入框 -->
<el-input
  v-model="form.videoUrl"
  placeholder="或直接输入视频URL（可选）"
  clearable
/>
```

## 使用流程

### 方式 1：文件上传（推荐）

1. 点击"新增"按钮
2. 填写视频标题
3. 点击封面上传区域，选择图片文件
4. 点击"选择视频文件"按钮，选择视频文件
5. 选择视频类型
6. 点击"确定"
7. 系统自动上传文件并填充 URL
8. 验证通过后保存

### 方式 2：手动输入 URL

1. 点击"新增"按钮
2. 填写视频标题
3. 在封面 URL 输入框中输入图片地址
4. 在视频 URL 输入框中输入视频地址
5. 选择视频类型
6. 点击"确定"
7. 直接保存

### 方式 3：混合使用

1. 上传封面图片（自动填充封面 URL）
2. 手动输入视频 URL
3. 或反过来：手动输入封面 URL，上传视频文件

## 验证逻辑

### 提交前验证

1. ✅ 视频标题必填（表单验证）
2. ✅ 视频类型必填（表单验证）

### 提交时验证

3. ✅ 视频封面必填（手动验证）
   - 可以通过文件上传获得
   - 也可以手动输入 URL

4. ✅ 视频 URL 必填（手动验证）
   - 可以通过文件上传获得
   - 也可以手动输入 URL

5. ✅ 视频时长自动填充（上传时后端返回）
   - 如果手动输入 URL，时长字段可以为空或手动填写

## 优势

### 1. 灵活性
- ✅ 支持文件上传
- ✅ 支持手动输入 URL
- ✅ 支持混合使用

### 2. 用户体验
- ✅ 不会在输入过程中频繁提示错误
- ✅ 只在提交时验证，避免干扰用户操作
- ✅ 清晰的提示信息

### 3. 容错性
- ✅ 上传失败时可以手动输入 URL
- ✅ 网络不好时可以先填写其他信息
- ✅ 可以随时清空输入重新选择

## 测试步骤

### 测试 1：纯文件上传

1. 打开新增对话框
2. 填写标题和类型
3. 只选择文件上传，不输入 URL
4. 点击确定
5. ✅ 应该成功提交

### 测试 2：纯手动输入

1. 打开新增对话框
2. 填写标题和类型
3. 只输入 URL，不选择文件
4. 点击确定
5. ✅ 应该成功提交

### 测试 3：混合使用

1. 打开新增对话框
2. 填写标题和类型
3. 上传封面图片
4. 手动输入视频 URL
5. 点击确定
6. ✅ 应该成功提交

### 测试 4：缺少必填项

1. 打开新增对话框
2. 填写标题和类型
3. 不上传文件，也不输入 URL
4. 点击确定
5. ✅ 应该提示"请上传视频封面或输入封面URL"

### 测试 5：只有封面没有视频

1. 打开新增对话框
2. 填写标题和类型
3. 只上传封面，不上传视频
4. 点击确定
5. ✅ 应该提示"请上传视频文件或输入视频URL"

## 常见问题

### Q1: 为什么移除了 videoDuration 的必填验证？

**A**: 视频时长会在上传视频时自动填充（后端计算）。如果用户手动输入视频 URL，时长可以为空或手动填写，不应该强制要求。

### Q2: 如果用户既上传文件又输入 URL，以哪个为准？

**A**: 以上传文件为准。上传成功后会覆盖输入框中的 URL。

### Q3: 上传失败了怎么办？

**A**:
1. 系统会显示错误提示
2. 用户可以重新选择文件上传
3. 或者直接在输入框中输入 URL
4. 两种方式都可以

### Q4: 可以先输入 URL，后来又想改成上传文件吗？

**A**: 可以。选择文件上传后，会覆盖之前输入的 URL。

## 总结

通过这次修复：

1. ✅ 解决了"选择文件后依然提示输入 URL"的问题
2. ✅ 提供了更灵活的使用方式（文件上传 + 手动输入）
3. ✅ 改善了用户体验（不会频繁提示错误）
4. ✅ 保持了数据完整性（提交时验证必填项）

用户现在可以：
- 纯文件上传
- 纯手动输入 URL
- 混合使用
- 随时切换方式

所有方式都能正常工作，不会再出现误导性的提示。
