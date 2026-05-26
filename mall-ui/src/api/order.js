import request from '@/utils/request'

export function createOrder(data) { return request.post('/order/create', data) }
export function getOrderDetail(id) { return request.get(`/order/${id}`) }
export function getOrderPage(params) { return request.get('/order/page', { params }) }
export function cancelOrder(id, reason) { return request.post(`/order/${id}/cancel`, null, { params: { reason } }) }
export function confirmReceive(id) { return request.post(`/order/${id}/confirm-receive`) }
