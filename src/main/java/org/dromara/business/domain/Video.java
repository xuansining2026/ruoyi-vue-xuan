package org.dromara.business.domain;

import org.dromara.common.tenant.core.TenantEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.translation.annotation.Translation;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.common.translation.constant.TransConstant;

import java.io.Serial;

/**
 * 视频运营对象 b_video
 *
 * @author 系统生成
 * @date 2026-03-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("b_video")
public class Video extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 视频标题
     */
    private String videoTitle;

    /**
     * 视频封面URL
     */
    private String videoCover;

    /**
     * 视频文件URL
     */
    private String videoUrl;

    /**
     * 视频分类
     */
    private String videoType;

    /**
     * 视频时长（秒）
     */
    private Integer videoDuration;

    /**
     * 播放次数
     */
    private Integer playCount;

    /**
     * 视频状态
     */
    private String videoStatus;

    /**
     * 视频创建人ID
     */
    private Long creatorId;

    /**
     * 视频创建人姓名
     */
    private String creatorName;

    /**
     * 审核人ID
     */
    private Long reviewerId;

    /**
     * 审核人姓名
     */
    private String reviewerName;

    /**
     * 审核时间
     */
    private Date reviewTime;

    /**
     * 记录状态
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志
     */
    @TableLogic
    private Long delFlag;


}
