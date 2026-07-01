import request from '@/utils/request'

export const getDashboardApi = () => request.get('/stats/dashboard')
export const getOrderCountApi = () => request.get('/stats/orderCount')
export const getSalesByCategoryApi = () => request.get('/stats/salesByCategory')
export const getTopProductsApi = (limit = 10) => request.get('/stats/topProducts', { params: { limit } })
