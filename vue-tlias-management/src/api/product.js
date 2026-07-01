import request from '@/utils/request'

export const queryPageApi = (name, categoryId, status, page, pageSize) =>
  request.get('/products', { params: { name, categoryId, status, page, pageSize } })
export const queryAllApi = () => request.get('/products/list')
export const queryByIdApi = (id) => request.get(`/products/${id}`)
export const addApi = (data) => request.post('/products', data)
export const updateApi = (data) => request.put('/products', data)
export const deleteApi = (ids) => request.delete('/products', { params: { ids } })
