package org.dromara.business.controller;

import java.util.List;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.web.core.BaseController;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.excel.utils.ExcelUtil;
import org.dromara.business.domain.vo.VideoVo;
import org.dromara.business.domain.bo.VideoBo;
import org.dromara.business.service.IVideoService;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.dromara.business.domain.vo.VideoUploadVo;

/**
 * 视频运营
 *
 * @author 系统生成
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/video")
public class VideoController extends BaseController {

    private final IVideoService videoService;

    /**
     * 查询视频运营列表
     */
    @SaCheckPermission("business:video:list")
    @GetMapping("/list")
    public TableDataInfo<VideoVo> list(VideoBo bo, PageQuery pageQuery) {
        return videoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出视频运营列表
     */
    @SaCheckPermission("business:video:export")
    @Log(title = "视频运营", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(VideoBo bo, HttpServletResponse response) {
        List<VideoVo> list = videoService.queryList(bo);
        ExcelUtil.exportExcel(list, "视频运营", VideoVo.class, response);
    }

    /**
     * 获取视频运营详细信息
     */
    @SaCheckPermission("business:video:query")
    @GetMapping("/{id}")
    public R<VideoVo> getInfo(@NotNull(message = "主键不能为空")
                                       @PathVariable Long id) {
        return R.ok(videoService.queryById(id));
    }

    /**
     * 新增视频运营
     */
    @SaCheckPermission("business:video:add")
    @Log(title = "视频运营", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody VideoBo bo) {
        return toAjax(videoService.insertByBo(bo));
    }

    /**
     * 修改视频运营
     */
    @SaCheckPermission("business:video:edit")
    @Log(title = "视频运营", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody VideoBo bo) {
        return toAjax(videoService.updateByBo(bo));
    }

    /**
     * 删除视频运营
     */
    @SaCheckPermission("business:video:remove")
    @Log(title = "视频运营", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] ids) {
        return toAjax(videoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 视频上架
     */
    @SaCheckPermission("business:video:edit")
    @Log(title = "视频上架", businessType = BusinessType.UPDATE)
    @PutMapping("/online/{id}")
    public R<Void> online(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        VideoVo video = videoService.queryById(id);
        if (video == null) {
            return R.fail("视频不存在");
        }
        VideoBo bo = new VideoBo();
        bo.setId(id);
        bo.setVideoStatus("1"); // 1=上架
        return toAjax(videoService.updateByBo(bo));
    }

    /**
     * 视频下架
     */
    @SaCheckPermission("business:video:edit")
    @Log(title = "视频下架", businessType = BusinessType.UPDATE)
    @PutMapping("/offline/{id}")
    public R<Void> offline(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        VideoVo video = videoService.queryById(id);
        if (video == null) {
            return R.fail("视频不存在");
        }
        VideoBo bo = new VideoBo();
        bo.setId(id);
        bo.setVideoStatus("0"); // 0=下架
        return toAjax(videoService.updateByBo(bo));
    }

    /**
     * 视频下载（返回视频URL供前端下载）
     */
    @SaCheckPermission("business:video:query")
    @Log(title = "视频下载", businessType = BusinessType.OTHER)
    @GetMapping("/download/{id}")
    public R<String> download(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        VideoVo video = videoService.queryById(id);
        if (video == null) {
            return R.fail("视频不存在");
        }
        if (video.getVideoUrl() == null || video.getVideoUrl().isEmpty()) {
            return R.fail("视频文件不存在");
        }
        return R.ok(video.getVideoUrl());
    }

    /**
     * 上传视频文件
     */
    @SaCheckPermission("business:video:upload")
    @Log(title = "视频上传", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<VideoUploadVo> upload(@RequestPart("file") MultipartFile file) {
        return R.ok(videoService.uploadVideo(file));
    }

    /**
     * 上传视频封面
     */
    @SaCheckPermission("business:video:upload")
    @Log(title = "封面上传", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping(value = "/uploadCover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> uploadCover(@RequestPart("file") MultipartFile file) {
        return R.ok(videoService.uploadCover(file));
    }
}
