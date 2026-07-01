import request from '@/utils/request'

export const queryProductsApi = (name, categoryId, page, pageSize) =>
  request.get('/student/products', { params: { name, categoryId, page, pageSize } })
export const getProductApi = (id) => request.get(`/student/products/${id}`)
export const createOrderApi = (data) => request.post('/student/orders', data)
export const queryOrdersApi = (status, page, pageSize) =>
  request.get('/student/orders', { params: { status, page, pageSize } })
export const getOrderDetailApi = (id) => request.get(`/student/orders/${id}`)
export const cancelOrderApi = (id) => request.put(`/student/orders/${id}/cancel`)
export const updateProfileApi = (data) => request.put('/student/profile', data)
export const updatePasswordApi = (data) => request.put('/student/password', data)
