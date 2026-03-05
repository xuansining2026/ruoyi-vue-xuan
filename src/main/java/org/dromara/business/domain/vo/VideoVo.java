package org.dromara.business.domain.vo;

import org.dromara.common.translation.annotation.Translation;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.dromara.common.translation.constant.TransConstant;
import org.dromara.business.domain.Video;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 视频运营视图对象 b_video
 *
 * @author 系统生成
 * @date 2026-03-04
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
     * 视频封面URLUrl
     */
    @Translation(type = TransConstant.OSS_ID_TO_URL, mapper = "videoCover")
    private String videoCoverUrl;
    /**
     * 视频文件URL
     */
    @ExcelProperty(value = "视频文件URL")
    private String videoUrl;

    /**
     * 视频分类
     */
    @ExcelProperty(value = "视频分类", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "b_video_type")
    private String videoType;

    /**
     * 视频时长（秒）
     */
    @ExcelProperty(value = "视频时长", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "秒=")
    private Integer videoDuration;

    /**
     * 播放次数
     */
    @ExcelProperty(value = "播放次数")
    private Integer playCount;

    /**
     * 视频状态
     */
    @ExcelProperty(value = "视频状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "b_video_status")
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
    @ExcelProperty(value = "记录状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    private String status;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;


}
