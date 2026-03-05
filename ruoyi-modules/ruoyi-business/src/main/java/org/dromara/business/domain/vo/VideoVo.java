package org.dromara.business.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import org.dromara.business.domain.Video;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 视频运营视图对象 b_video
 *
 * @author 系统生成
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Video.class)
public class VideoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ExcelProperty(value = "主键ID")
    private Long id;

    /**
     * 视频标题
     */
    @ExcelProperty(value = "视频标题")
    private String videoTitle;

    /**
     * 视频封面URL
     */
    @ExcelProperty(value = "视频封面URL")
    private String videoCover;

    /**
     * 视频文件URL
     */
    @ExcelProperty(value = "视频文件URL")
    private String videoUrl;

    /**
     * 视频分类
     */
    @ExcelProperty(value = "视频分类", converter = cn.idev.excel.converters.string.StringStringConverter.class)
    private String videoType;

    /**
     * 视频时长（秒）
     */
    @ExcelProperty(value = "视频时长（秒）")
    private Integer videoDuration;

    /**
     * 播放次数
     */
    @ExcelProperty(value = "播放次数")
    private Integer playCount;

    /**
     * 视频状态
     */
    @ExcelProperty(value = "视频状态", converter = cn.idev.excel.converters.string.StringStringConverter.class)
    private String videoStatus;

    /**
     * 视频创建人ID
     */
    @ExcelProperty(value = "视频创建人ID")
    private Long creatorId;

    /**
     * 视频创建人姓名
     */
    @ExcelProperty(value = "视频创建人姓名")
    private String creatorName;

    /**
     * 审核人ID
     */
    @ExcelProperty(value = "审核人ID")
    private Long reviewerId;

    /**
     * 审核人姓名
     */
    @ExcelProperty(value = "审核人姓名")
    private String reviewerName;

    /**
     * 审核时间
     */
    @ExcelProperty(value = "审核时间")
    private Date reviewTime;

    /**
     * 记录状态
     */
    @ExcelProperty(value = "记录状态", converter = cn.idev.excel.converters.string.StringStringConverter.class)
    private String status;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;
}
