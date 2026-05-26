import request from '@/utils/request'

export function getDashboard() { return request.get('/admin/dashboard') }
export function getAdminProducts(params) { return request.get('/admin/product/page', { params }) }
export function updateProduct(id, data) { return request.put(`/admin/product/${id}`, data) }
export function getAdminOrders(params) { return request.get('/admin/order/page', { params }) }
export function updateOrderStatus(id, status) { return request.put(`/admin/order/${id}/status`, null, { params: { status } }) }
export function getAdminUsers(params) { return request.get('/admin/user/page', { params }) }
export function createAdminUser(data) { return request.post('/admin/user', data) }
export function updateAdminUser(id, data) { return request.put(`/admin/user/${id}`, data) }
export function deleteAdminUser(id) { return request.delete(`/admin/user/${id}`) }
export function updateUserStatus(id, status) { return updateAdminUser(id, { status }) }
export function getStockList(params) { return request.get('/admin/inventory/stock/page', { params }) }
export function createStock(data) { return request.post('/admin/inventory/stock', data) }
export function updateStock(id, data) { return request.put(`/admin/inventory/stock/${id}`, data) }
export function adjustStock(id, data) { return request.post(`/admin/inventory/stock/${id}/adjust`, data) }
export function deleteStock(id) { return request.delete(`/admin/inventory/stock/${id}`) }
export function getCouponTemplates(params) { return request.get('/admin/coupon/template/page', { params }) }
export function createCouponTemplate(data) { return request.post('/admin/coupon/template', data) }
export function updateCouponTemplate(id, data) { return request.put(`/admin/coupon/template/${id}`, data) }
export function deleteCouponTemplate(id) { return request.delete(`/admin/coupon/template/${id}`) }
export function getSeckillActivities(params) { return request.get('/admin/seckill/activity/page', { params }) }
export function createSeckillActivity(data) { return request.post('/admin/seckill/activity', data) }
export function updateSeckillActivity(id, data) { return request.put(`/admin/seckill/activity/${id}`, data) }
export function deleteSeckillActivity(id) { return request.delete(`/admin/seckill/activity/${id}`) }
