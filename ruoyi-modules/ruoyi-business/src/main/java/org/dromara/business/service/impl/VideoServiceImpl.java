package org.dromara.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.oss.core.OssClient;
import org.dromara.common.oss.entity.UploadResult;
import org.dromara.common.oss.factory.OssFactory;
import org.dromara.business.domain.Video;
import org.dromara.business.domain.bo.VideoBo;
import org.dromara.business.domain.vo.VideoVo;
import org.dromara.business.domain.vo.VideoUploadVo;
import org.dromara.business.mapper.VideoMapper;
import org.dromara.business.service.IVideoService;
import cn.hutool.core.util.ObjectUtil;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 视频运营Service业务层处理
 *
 * @author 系统生成
 */
@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements IVideoService {

    private final VideoMapper baseMapper;

    /**
     * 查询视频运营
     */
    @Override
    public VideoVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询视频运营列表
     */
    @Override
    public TableDataInfo<VideoVo> queryPageList(VideoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Video> lqw = buildQueryWrapper(bo);
        Page<VideoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询视频运营列表
     */
    @Override
    public List<VideoVo> queryList(VideoBo bo) {
        LambdaQueryWrapper<Video> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    /**
     * 新增视频运营
     */
    @Override
    public Boolean insertByBo(VideoBo bo) {
        Video add = MapstructUtils.convert(bo, Video.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改视频运营
     */
    @Override
    public Boolean updateByBo(VideoBo bo) {
        Video update = MapstructUtils.convert(bo, Video.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Video entity) {
        // TODO 做一些数据校验，如唯一约束
    }

    /**
     * 批量删除视频运营
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 做一些业务上的校验，判断是否需要校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<Video> buildQueryWrapper(VideoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Video> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getVideoTitle()), Video::getVideoTitle, bo.getVideoTitle());
        lqw.eq(StringUtils.isNotBlank(bo.getVideoType()), Video::getVideoType, bo.getVideoType());
        lqw.eq(StringUtils.isNotBlank(bo.getVideoStatus()), Video::getVideoStatus, bo.getVideoStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), Video::getStatus, bo.getStatus());
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
            Video::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        return lqw;
    }

    /**
     * 允许的视频文件类型
     */
    private static final Set<String> ALLOWED_VIDEO_TYPES = Set.of(
        "video/mp4", "video/avi", "video/mov", "video/wmv", "video/flv", "video/mkv"
    );

    /**
     * 允许的图片文件类型
     */
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
        "image/jpeg", "image/png", "image/gif", "image/webp", "image/jpg"
    );

    /**
     * 最大视频文件大小（500MB）
     */
    private static final long MAX_VIDEO_SIZE = 500 * 1024 * 1024;

    /**
     * 最大图片文件大小（10MB）
     */
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;

    /**
     * 上传视频文件
     */
    @Override
    public VideoUploadVo uploadVideo(MultipartFile file) {
        if (ObjectUtil.isNull(file) || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }

        // 1. 校验文件类型
        String contentType = file.getContentType();
        if (!ALLOWED_VIDEO_TYPES.contains(contentType)) {
            throw new ServiceException("不支持的视频文件类型，仅支持 MP4、AVI、MOV、WMV、FLV、MKV 格式");
        }

        // 2. 校验文件大小
        if (file.getSize() > MAX_VIDEO_SIZE) {
            throw new ServiceException("视频文件大小不能超过 500MB");
        }

        // 3. 提取文件后缀
        String originalFileName = file.getOriginalFilename();
        String suffix = StringUtils.substring(originalFileName,
            originalFileName.lastIndexOf("."),
            originalFileName.length());

        // 4. 获取 OSS 客户端（默认配置）
        OssClient storage = OssFactory.instance();

        // 5. 上传视频文件
        UploadResult uploadResult;
        try {
            uploadResult = storage.uploadSuffix(file.getBytes(), suffix, contentType);
        } catch (IOException e) {
            throw new ServiceException("视频上传失败：" + e.getMessage());
        }

        // 6. 构建返回结果
        VideoUploadVo uploadVo = new VideoUploadVo();
        uploadVo.setVideoUrl(uploadResult.getUrl());
        uploadVo.setFileName(originalFileName);
        uploadVo.setFileSize(file.getSize());
        // 视频时长需要前端或其他方式获取，这里暂不处理
        uploadVo.setVideoDuration(0);

        return uploadVo;
    }

    /**
     * 上传视频封面
     */
    @Override
    public String uploadCover(MultipartFile file) {
        if (ObjectUtil.isNull(file) || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }

        // 1. 校验文件类型
        String contentType = file.getContentType();
        if (!ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new ServiceException("不支持的图片文件类型，仅支持 JPG、JPEG、PNG、GIF、WEBP 格式");
        }

        // 2. 校验文件大小
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new ServiceException("图片文件大小不能超过 10MB");
        }

        // 3. 提取文件后缀
        String originalFileName = file.getOriginalFilename();
        String suffix = StringUtils.substring(originalFileName,
            originalFileName.lastIndexOf("."),
            originalFileName.length());

        // 4. 获取 OSS 客户端（默认配置）
        OssClient storage = OssFactory.instance();

        // 5. 上传封面图片
        UploadResult uploadResult;
        try {
            uploadResult = storage.uploadSuffix(file.getBytes(), suffix, contentType);
        } catch (IOException e) {
            throw new ServiceException("封面上传失败：" + e.getMessage());
        }

        // 6. 返回封面 URL
        return uploadResult.getUrl();
    }
}
