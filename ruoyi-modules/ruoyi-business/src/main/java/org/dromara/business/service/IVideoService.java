package org.dromara.business.service;

import org.dromara.business.domain.bo.VideoBo;
import org.dromara.business.domain.vo.VideoVo;
import org.dromara.business.domain.vo.VideoUploadVo;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;
import java.util.Collection;
import java.util.List;

/**
 * 视频运营Service接口
 *
 * @author 系统生成
 */
public interface IVideoService {

    /**
     * 查询视频运营
     */
    VideoVo queryById(Long id);

    /**
     * 查询视频运营列表
     */
    TableDataInfo<VideoVo> queryPageList(VideoBo bo, PageQuery pageQuery);

    /**
     * 查询视频运营列表
     */
    List<VideoVo> queryList(VideoBo bo);

    /**
     * 新增视频运营
     */
    Boolean insertByBo(VideoBo bo);

    /**
     * 修改视频运营
     */
    Boolean updateByBo(VideoBo bo);

    /**
     * 校验并批量删除视频运营信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 上传视频文件
     */
    VideoUploadVo uploadVideo(MultipartFile file);

    /**
     * 上传视频封面
     */
    String uploadCover(MultipartFile file);
}
