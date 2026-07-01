import request from '@/utils/request'

export const queryAllApi = () => request.get('/categories')
export const queryByIdApi = (id) => request.get(`/categories/${id}`)
export const addApi = (data) => request.post('/categories', data)
export const updateApi = (data) => request.put('/categories', data)
export const deleteByIdApi = (id) => request.delete(`/categories?id=${id}`)
