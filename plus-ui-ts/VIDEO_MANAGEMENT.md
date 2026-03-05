# 视频运营管理功能 - 前端使用指南

## 📁 文件结构

```
plus-ui-ts/
├── src/
│   ├── api/
│   │   └── business/
│   │       └── video/
│   │           ├── index.ts          # API 服务函数
│   │           └── types.ts          # TypeScript 类型定义
│   └── views/
│       └── business/
│           └── video/
│               └── index.vue         # 视频管理页面
```

## 🚀 功能特性

### 1. 视频列表管理
- ✅ 分页查询视频列表
- ✅ 多条件搜索（标题、类型、状态、创建人）
- ✅ 视频封面预览
- ✅ 视频状态标签显示

### 2. 视频 CRUD 操作
- ✅ 新增视频
- ✅ 修改视频信息
- ✅ 删除视频（支持批量删除）
- ✅ 查看视频详情

### 3. 视频运营功能
- ✅ 视频上架（status: 0 → 1）
- ✅ 视频下架（status: 1 → 0）
- ✅ 视频下载

### 4. 数据导出
- ✅ 导出视频数据为 Excel

## 🔧 API 接口说明

### 基础 CRUD
```typescript
// 查询列表
listVideo(query?: VideoQuery): AxiosPromise<VideoVO[]>

// 查询详情
getVideo(id: string | number): AxiosPromise<VideoVO>

// 新增
addVideo(data: VideoForm)

// 修改
updateVideo(data: VideoForm)

// 删除
delVideo(id: string | number | Array<string | number>)
```

### 运营功能
```typescript
// 上架
onlineVideo(id: string | number)

// 下架
offlineVideo(id: string | number)

// 下载
downloadVideo(id: string | number)

// 导出
exportVideo(query?: VideoQuery)
```

## 📊 数据字段说明

### VideoVO（视图对象）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | string \| number | 主键ID |
| videoTitle | string | 视频标题 |
| videoCover | string | 视频封面URL |
| videoUrl | string | 视频URL |
| videoType | string | 视频类型（1图片 2文字 3视频） |
| videoDuration | number | 视频时长(秒) |
| playCount | number | 播放次数 |
| videoStatus | string | 视频状态（0待审核 1通过 2拒绝） |
| creatorId | string \| number | 创建人ID |
| creatorName | string | 创建人姓名 |
| reviewerId | string \| number | 审核人ID |
| reviewerName | string | 审核人姓名 |
| reviewTime | string | 审核时间 |
| status | string | 状态（0正常 1停用） |
| createTime | string | 创建时间 |
| updateTime | string | 更新时间 |
| remark | string | 备注 |

## 🎨 页面功能说明

### 搜索区域
- 视频标题：模糊搜索
- 视频类型：下拉选择（图片/文字/视频广告）
- 视频状态：下拉选择（待审核/审核通过/审核拒绝）
- 创建人：模糊搜索
- 状态：下拉选择（正常/停用）

### 操作按钮
- **新增**：打开新增对话框
- **修改**：修改选中的视频（单选）
- **删除**：删除选中的视频（支持多选）
- **导出**：导出当前查询条件的数据

### 表格操作列
- **查看**：查看视频详细信息
- **修改**：修改视频信息
- **删除**：删除当前视频
- **上架/下架**：切换视频上下架状态
- **下载**：下载视频文件

## 🔐 权限配置

需要在后端配置以下权限：

```
business:video:list     # 查询列表
business:video:query    # 查询详情
business:video:add      # 新增
business:video:edit     # 修改
business:video:remove   # 删除
business:video:export   # 导出
```

## 🌐 路由配置

需要在路由配置中添加：

```typescript
{
  path: '/business/video',
  component: () => import('@/views/business/video/index.vue'),
  name: 'Video',
  meta: {
    title: '视频管理',
    icon: 'video'
  }
}
```

## 📝 使用示例

### 1. 启动前端项目

```bash
cd plus-ui-ts
npm install
npm run dev
```

### 2. 访问页面

浏览器访问：`http://localhost:5173/business/video`

### 3. 配置后端地址

确保 `.env.development` 中配置了正确的后端地址：

```env
VITE_APP_BASE_API = 'http://localhost:8080'
```

## 🔗 与后端集成

### 认证配置

前端请求会自动携带以下 headers：

```typescript
{
  'Authorization': 'Bearer ' + token,
  'clientid': 'e5cd7e4891bf95d1d19206ce24a7b32e',
  'tenant-id': '000000'
}
```

### 请求拦截器

已在 `@/utils/request.ts` 中配置，无需额外处理。

## 🎯 下一步

1. **菜单配置**：在系统管理 → 菜单管理中添加视频管理菜单
2. **权限分配**：在系统管理 → 角色管理中分配视频管理权限
3. **字典配置**：确认字典类型 `b_video_type` 和 `b_video_status` 已配置
4. **测试**：登录系统后访问视频管理页面进行测试

## ⚠️ 注意事项

1. 视频下载功能需要后端返回正确的文件流
2. 视频封面和视频URL需要是可访问的完整URL
3. 上架/下架操作会修改 `status` 字段（0正常 1停用）
4. 删除操作是逻辑删除，不会真正删除数据

## 🐛 常见问题

### Q1: 页面显示 404
**A:** 检查路由配置是否正确，确保路由路径与菜单配置一致。

### Q2: 接口请求失败
**A:** 检查后端服务是否启动，检查 `.env.development` 中的 API 地址是否正确。

### Q3: 权限不足
**A:** 检查当前用户角色是否分配了视频管理相关权限。

### Q4: 视频下载失败
**A:** 检查后端 `/business/video/download/{id}` 接口是否正常返回文件流。

---

**开发完成时间**: 2026-03-04
**后端模块**: ruoyi-business
**前端项目**: plus-ui-ts
