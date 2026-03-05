import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { VideoVO, VideoForm, VideoQuery } from '@/api/business/video/types';

/**
 * 查询视频列表
 * @param query
 * @returns {*}
 */
export const listVideo = (query?: VideoQuery): AxiosPromise<VideoVO[]> => {
  return request({
    url: '/business/video/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询视频详细
 * @param id
 */
export const getVideo = (id: string | number): AxiosPromise<VideoVO> => {
  return request({
    url: '/business/video/' + id,
    method: 'get'
  });
};

/**
 * 新增视频
 * @param data
 */
export const addVideo = (data: VideoForm) => {
  return request({
    url: '/business/video',
    method: 'post',
    data: data
  });
};

/**
 * 修改视频
 * @param data
 */
export const updateVideo = (data: VideoForm) => {
  return request({
    url: '/business/video',
    method: 'put',
    data: data
  });
};

/**
 * 删除视频
 * @param id
 */
export const delVideo = (id: string | number | Array<string | number>) => {
  return request({
    url: '/business/video/' + id,
    method: 'delete'
  });
};

/**
 * 视频上架
 * @param id
 */
export const onlineVideo = (id: string | number) => {
  return request({
    url: '/business/video/online/' + id,
    method: 'put'
  });
};

/**
 * 视频下架
 * @param id
 */
export const offlineVideo = (id: string | number) => {
  return request({
    url: '/business/video/offline/' + id,
    method: 'put'
  });
};

/**
 * 下载视频
 * @param id
 */
export const downloadVideo = (id: string | number) => {
  return request({
    url: '/business/video/download/' + id,
    method: 'get',
    responseType: 'blob'
  });
};

/**
 * 导出视频数据
 * @param query
 */
export const exportVideo = (query?: VideoQuery) => {
  return request({
    url: '/business/video/export',
    method: 'post',
    data: query,
    responseType: 'blob'
  });
};

/**
 * 上传视频文件
 * @param file 视频文件
 */
export const uploadVideo = (file: File) => {
  const formData = new FormData();
  formData.append('file', file);
  return request({
    url: '/business/video/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 300000 // 5分钟超时
  });
};

/**
 * 上传视频封面
 * @param file 封面图片文件
 */
export const uploadCover = (file: File): AxiosPromise<string> => {
  const formData = new FormData();
  formData.append('file', file);
  return request({
    url: '/business/video/uploadCover',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
};
