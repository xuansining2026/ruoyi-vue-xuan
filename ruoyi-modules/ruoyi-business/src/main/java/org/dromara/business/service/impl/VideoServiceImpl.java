package org.dromara.business.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.business.domain.Video;
import org.dromara.business.domain.bo.VideoBo;
import org.dromara.business.domain.vo.VideoVo;
import org.dromara.business.mapper.VideoMapper;
import org.dromara.business.service.IVideoService;
import java.util.Collection;
import java.util.List;
import java.util.Map;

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
}
