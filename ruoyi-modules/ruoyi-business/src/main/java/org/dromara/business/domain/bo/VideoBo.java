package org.dromara.business.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import org.dromara.business.domain.Video;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;
import java.util.Date;

/**
 * 视频运营业务对象 b_video
 *
 * @author 系统生成
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Video.class, reverseConvertGenerate = false)
public class VideoBo extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 视频标题
     */
    @NotBlank(message = "视频标题不能为空", groups = {AddGroup.class, EditGroup.class})
    private String videoTitle;

    /**
     * 视频封面URL
     */
    private String videoCover;

    /**
     * 视频文件URL
     */
    @NotBlank(message = "视频文件URL不能为空", groups = {AddGroup.class, EditGroup.class})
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
     * 视频状态(0下架 1上架)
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
     * 记录状态(0正常 1停用)
     */
    private String status;
}
