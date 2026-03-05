package org.dromara.business.service;

import org.dromara.business.domain.vo.VideoVo;
import org.dromara.business.domain.bo.VideoBo;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 视频运营Service接口
 *
 * @author 系统生成
 * @date 2026-03-04
 */
public interface IVideoService {

    /**
     * 查询视频运营
     *
     * @param id 主键
     * @return 视频运营
     */
    VideoVo queryById(Long id);

    /**
     * 分页查询视频运营列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 视频运营分页列表
     */
    TableDataInfo<VideoVo> queryPageList(VideoBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的视频运营列表
     *
     * @param bo 查询条件
     * @return 视频运营列表
     */
    List<VideoVo> queryList(VideoBo bo);

    /**
     * 新增视频运营
     *
     * @param bo 视频运营
     * @return 是否新增成功
     */
    Boolean insertByBo(VideoBo bo);

    /**
     * 修改视频运营
     *
     * @param bo 视频运营
     * @return 是否修改成功
     */
    Boolean updateByBo(VideoBo bo);

    /**
     * 校验并批量删除视频运营信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
