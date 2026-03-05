package org.dromara.business.domain.vo;

import lombok.Data;
import java.io.Serializable;

/**
 * 视频上传返回对象
 *
 * @author 系统生成
 */
@Data
public class VideoUploadVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 视频URL
     */
    private String videoUrl;

    /**
     * 视频封面URL
     */
    private String videoCover;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 视频时长（秒）
     */
    private Integer videoDuration;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;
}
