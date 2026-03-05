export interface VideoVO {
  /**
   * 主键ID
   */
  id: string | number;

  /**
   * 视频标题
   */
  videoTitle: string;

  /**
   * 视频封面URL
   */
  videoCover: string;

  /**
   * 视频URL
   */
  videoUrl: string;

  /**
   * 视频类型
   */
  videoType: string;

  /**
   * 视频时长(秒)
   */
  videoDuration: number;

  /**
   * 播放次数
   */
  playCount: number;

  /**
   * 视频状态(0待审核 1审核通过 2审核拒绝)
   */
  videoStatus: string;

  /**
   * 创建人ID
   */
  creatorId: string | number;

  /**
   * 创建人姓名
   */
  creatorName: string;

  /**
   * 审核人ID
   */
  reviewerId?: string | number;

  /**
   * 审核人姓名
   */
  reviewerName?: string;

  /**
   * 审核时间
   */
  reviewTime?: string;

  /**
   * 状态(0正常 1停用)
   */
  status: string;

  /**
   * 创建时间
   */
  createTime: string;

  /**
   * 更新时间
   */
  updateTime?: string;

  /**
   * 备注
   */
  remark?: string;
}

export interface VideoForm extends BaseEntity {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 视频标题
   */
  videoTitle?: string;

  /**
   * 视频封面URL
   */
  videoCover?: string;

  /**
   * 视频URL
   */
  videoUrl?: string;

  /**
   * 视频类型
   */
  videoType?: string;

  /**
   * 视频时长(秒)
   */
  videoDuration?: number;

  /**
   * 播放次数
   */
  playCount?: number;

  /**
   * 视频状态(0待审核 1审核通过 2审核拒绝)
   */
  videoStatus?: string;

  /**
   * 创建人ID
   */
  creatorId?: string | number;

  /**
   * 创建人姓名
   */
  creatorName?: string;

  /**
   * 审核人ID
   */
  reviewerId?: string | number;

  /**
   * 审核人姓名
   */
  reviewerName?: string;

  /**
   * 审核时间
   */
  reviewTime?: string;

  /**
   * 状态(0正常 1停用)
   */
  status?: string;

  /**
   * 备注
   */
  remark?: string;
}

export interface VideoQuery extends PageQuery {
  /**
   * 视频标题
   */
  videoTitle?: string;

  /**
   * 视频类型
   */
  videoType?: string;

  /**
   * 视频状态(0待审核 1审核通过 2审核拒绝)
   */
  videoStatus?: string;

  /**
   * 创建人姓名
   */
  creatorName?: string;

  /**
   * 状态(0正常 1停用)
   */
  status?: string;

  /**
   * 创建时间范围
   */
  params?: {
    beginCreateTime?: string;
    endCreateTime?: string;
  };
}
