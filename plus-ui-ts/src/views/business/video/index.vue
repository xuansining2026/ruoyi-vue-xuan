<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="视频标题" prop="videoTitle">
              <el-input v-model="queryParams.videoTitle" placeholder="请输入视频标题" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="视频类型" prop="videoType">
              <el-select v-model="queryParams.videoType" placeholder="请选择视频类型" clearable>
                <el-option label="图片广告" value="1" />
                <el-option label="文字广告" value="2" />
                <el-option label="视频广告" value="3" />
              </el-select>
            </el-form-item>
            <el-form-item label="视频状态" prop="videoStatus">
              <el-select v-model="queryParams.videoStatus" placeholder="请选择视频状态" clearable>
                <el-option label="待审核" value="0" />
                <el-option label="审核通过" value="1" />
                <el-option label="审核拒绝" value="2" />
              </el-select>
            </el-form-item>
            <el-form-item label="创建人" prop="creatorName">
              <el-input v-model="queryParams.creatorName" placeholder="请输入创建人姓名" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
                <el-option label="正常" value="0" />
                <el-option label="停用" value="1" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
              <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </transition>

    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button v-hasPermi="['business:video:add']" type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['business:video:edit']" type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['business:video:remove']" type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button v-hasPermi="['business:video:export']" type="warning" plain icon="Download" @click="handleExport">导出</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="videoList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="视频ID" align="center" prop="id" width="80" />
        <el-table-column label="视频封面" align="center" prop="videoCover" width="100">
          <template #default="scope">
            <el-image
              v-if="scope.row.videoCover"
              :src="scope.row.videoCover"
              :preview-src-list="[scope.row.videoCover]"
              fit="cover"
              style="width: 60px; height: 60px"
            />
          </template>
        </el-table-column>
        <el-table-column label="视频标题" align="center" prop="videoTitle" :show-overflow-tooltip="true" width="200" />
        <el-table-column label="视频类型" align="center" prop="videoType" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.videoType === '1'" type="primary">图片广告</el-tag>
            <el-tag v-else-if="scope.row.videoType === '2'" type="success">文字广告</el-tag>
            <el-tag v-else-if="scope.row.videoType === '3'" type="info">视频广告</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时长(秒)" align="center" prop="videoDuration" width="100" />
        <el-table-column label="播放次数" align="center" prop="playCount" width="100" />
        <el-table-column label="视频状态" align="center" prop="videoStatus" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.videoStatus === '0'" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.videoStatus === '1'" type="success">审核通过</el-tag>
            <el-tag v-else-if="scope.row.videoStatus === '2'" type="danger">审核拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建人" align="center" prop="creatorName" width="100" />
        <el-table-column label="审核人" align="center" prop="reviewerName" width="100" />
        <el-table-column label="状态" align="center" prop="status" width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.status === '0'" type="success">正常</el-tag>
            <el-tag v-else type="danger">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="280" fixed="right">
          <template #default="scope">
            <el-tooltip content="查看" placement="top">
              <el-button v-hasPermi="['business:video:query']" link type="primary" icon="View" @click="handleView(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button v-hasPermi="['business:video:edit']" link type="primary" icon="Edit" @click="handleUpdate(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button v-hasPermi="['business:video:remove']" link type="primary" icon="Delete" @click="handleDelete(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip v-if="scope.row.status === '1'" content="上架" placement="top">
              <el-button v-hasPermi="['business:video:edit']" link type="success" icon="Top" @click="handleOnline(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip v-else content="下架" placement="top">
              <el-button v-hasPermi="['business:video:edit']" link type="warning" icon="Bottom" @click="handleOffline(scope.row)"></el-button>
            </el-tooltip>
            <el-tooltip content="下载" placement="top">
              <el-button v-hasPermi="['business:video:query']" link type="info" icon="Download" @click="handleDownload(scope.row)"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>
    <!-- 添加或修改视频对话框 -->
    <el-dialog v-model="dialog.visible" :title="dialog.title" width="600px" append-to-body>
      <el-form ref="videoFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="视频标题" prop="videoTitle">
          <el-input v-model="form.videoTitle" placeholder="请输入视频标题" />
        </el-form-item>
        <el-form-item label="视频封面" prop="videoCover">
          <el-input v-model="form.videoCover" placeholder="请输入视频封面URL" />
        </el-form-item>
        <el-form-item label="视频URL" prop="videoUrl">
          <el-input v-model="form.videoUrl" placeholder="请输入视频URL" />
        </el-form-item>
        <el-form-item label="视频类型" prop="videoType">
          <el-select v-model="form.videoType" placeholder="请选择视频类型">
            <el-option label="图片广告" value="1" />
            <el-option label="文字广告" value="2" />
            <el-option label="视频广告" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="视频时长(秒)" prop="videoDuration">
          <el-input-number v-model="form.videoDuration" :min="0" placeholder="请输入视频时长" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看视频详情对话框 -->
    <el-dialog v-model="viewDialog.visible" title="视频详情" width="700px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="视频ID">{{ viewData.id }}</el-descriptions-item>
        <el-descriptions-item label="视频标题">{{ viewData.videoTitle }}</el-descriptions-item>
        <el-descriptions-item label="视频类型">
          <el-tag v-if="viewData.videoType === '1'" type="primary">图片广告</el-tag>
          <el-tag v-else-if="viewData.videoType === '2'" type="success">文字广告</el-tag>
          <el-tag v-else-if="viewData.videoType === '3'" type="info">视频广告</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="视频状态">
          <el-tag v-if="viewData.videoStatus === '0'" type="warning">待审核</el-tag>
          <el-tag v-else-if="viewData.videoStatus === '1'" type="success">审核通过</el-tag>
          <el-tag v-else-if="viewData.videoStatus === '2'" type="danger">审核拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="视频时长">{{ viewData.videoDuration }} 秒</el-descriptions-item>
        <el-descriptions-item label="播放次数">{{ viewData.playCount }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ viewData.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="审核人">{{ viewData.reviewerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ viewData.reviewTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="viewData.status === '0'" type="success">正常</el-tag>
          <el-tag v-else type="danger">停用</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ viewData.updateTime }}</el-descriptions-item>
        <el-descriptions-item label="视频封面" :span="2">
          <el-image v-if="viewData.videoCover" :src="viewData.videoCover" :preview-src-list="[viewData.videoCover]" fit="contain" style="width: 200px; height: 150px" />
        </el-descriptions-item>
        <el-descriptions-item label="视频URL" :span="2">
          <el-link :href="viewData.videoUrl" target="_blank" type="primary">{{ viewData.videoUrl }}</el-link>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ viewData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewDialog.visible = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Video" lang="ts">
import { listVideo, getVideo, delVideo, addVideo, updateVideo, onlineVideo, offlineVideo, downloadVideo } from '@/api/business/video';
import { VideoVO, VideoQuery, VideoForm } from '@/api/business/video/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const videoList = ref<VideoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const videoFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const viewDialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const viewData = ref<VideoVO>({} as VideoVO);

const initFormData: VideoForm = {
  id: undefined,
  videoTitle: undefined,
  videoCover: undefined,
  videoUrl: undefined,
  videoType: undefined,
  videoDuration: undefined,
  playCount: 0,
  videoStatus: '0',
  creatorId: undefined,
  creatorName: undefined,
  reviewerId: undefined,
  reviewerName: undefined,
  reviewTime: undefined,
  status: '0',
  remark: undefined
};

const data = reactive<PageData<VideoForm, VideoQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    videoTitle: undefined,
    videoType: undefined,
    videoStatus: undefined,
    creatorName: undefined,
    status: undefined
  },
  rules: {
    videoTitle: [{ required: true, message: '视频标题不能为空', trigger: 'blur' }],
    videoCover: [{ required: true, message: '视频封面不能为空', trigger: 'blur' }],
    videoUrl: [{ required: true, message: '视频URL不能为空', trigger: 'blur' }],
    videoType: [{ required: true, message: '视频类型不能为空', trigger: 'change' }],
    videoDuration: [{ required: true, message: '视频时长不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询视频列表 */
const getList = async () => {
  loading.value = true;
  const res = await listVideo(queryParams.value);
  videoList.value = res.rows;
  total.value = res.total;
  loading.value = false;
};

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
};

/** 表单重置 */
const reset = () => {
  form.value = { ...initFormData };
  videoFormRef.value?.resetFields();
};

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

/** 多选框选中数据 */
const handleSelectionChange = (selection: VideoVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '添加视频';
};

/** 查看按钮操作 */
const handleView = async (row: VideoVO) => {
  const res = await getVideo(row.id);
  viewData.value = res.data;
  viewDialog.visible = true;
};

/** 修改按钮操作 */
const handleUpdate = async (row?: VideoVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getVideo(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改视频';
};

/** 提交按钮 */
const submitForm = () => {
  videoFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateVideo(form.value).finally(() => (buttonLoading.value = false));
        proxy?.$modal.msgSuccess('修改成功');
      } else {
        await addVideo(form.value).finally(() => (buttonLoading.value = false));
        proxy?.$modal.msgSuccess('新增成功');
      }
      dialog.visible = false;
      await getList();
    }
  });
};

/** 删除按钮操作 */
const handleDelete = async (row?: VideoVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除视频编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delVideo(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

/** 上架按钮操作 */
const handleOnline = async (row: VideoVO) => {
  await proxy?.$modal.confirm('是否确认上架视频"' + row.videoTitle + '"？');
  await onlineVideo(row.id);
  proxy?.$modal.msgSuccess('上架成功');
  await getList();
};

/** 下架按钮操作 */
const handleOffline = async (row: VideoVO) => {
  await proxy?.$modal.confirm('是否确认下架视频"' + row.videoTitle + '"？');
  await offlineVideo(row.id);
  proxy?.$modal.msgSuccess('下架成功');
  await getList();
};

/** 下载按钮操作 */
const handleDownload = async (row: VideoVO) => {
  try {
    const res = await downloadVideo(row.id);
    const blob = new Blob([res.data], { type: 'video/mp4' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = row.videoTitle + '.mp4';
    link.click();
    window.URL.revokeObjectURL(url);
    proxy?.$modal.msgSuccess('下载成功');
  } catch (error) {
    proxy?.$modal.msgError('下载失败');
  }
};

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download(
    'business/video/export',
    {
      ...queryParams.value
    },
    `video_${new Date().getTime()}.xlsx`
  );
};

onMounted(() => {
  getList();
});
</script>
