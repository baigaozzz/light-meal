import request from '@/utils/request'

export const queryPageApi = (orderNo, status, pickupMethod, page, pageSize) =>
  request.get('/orders', { params: { orderNo, status, pickupMethod, page, pageSize } })
export const queryByIdApi = (id) => request.get(`/orders/${id}`)
export const addApi = (data) => request.post('/orders', data)
export const updateStatusApi = (id, status) => request.put(`/orders/${id}/status`, { status })
