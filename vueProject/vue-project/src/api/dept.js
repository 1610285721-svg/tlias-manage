import request from '@/utils/request';

//查询全部部门数据
const queryAllApi = () => {
   return request.get('/depts');
}

export {queryAllApi};

//新增
export const addApi = (data) => {
  return request.post('/depts', data);
}

//修改
export const updateApi = (data) => {
  return request.put(`/depts`, data);
}

//删除
export const deleteByIdApi = (id) => {
  return request.delete(`/depts?id=${id}`);
}

//查询单个部门
export const queryByIdApi = (id) => {
  return request.get(`/depts/${id}`);
}