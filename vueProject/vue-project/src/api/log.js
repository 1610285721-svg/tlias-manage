import request from '@/utils/request';

// 分页查询操作日志
export const queryPageApi = (page, pageSize) => {
  return request.get(`/log/page?page=${page}&pageSize=${pageSize}`);
};
