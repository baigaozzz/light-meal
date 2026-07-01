import request from '@/utils/request'

export const queryPageApi = (name, phone, role, page, pageSize) =>
  request.get('/users', { params: { name, phone, role, page, pageSize } })
export const queryByIdApi = (id) => request.get(`/users/${id}`)
export const addApi = (data) => request.post('/users', data)
export const updateApi = (data) => request.put('/users', data)
export const deleteApi = (ids) => request.delete('/users', { params: { ids } })
