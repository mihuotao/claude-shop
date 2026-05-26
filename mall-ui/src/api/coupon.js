import request from '@/utils/request'

export function getTemplate(id) { return request.get(`/coupon/template/${id}`) }
export function receiveCoupon(templateId) { return request.post(`/coupon/receive/${templateId}`) }
export function getUserCoupons(status) { return request.get('/coupon/list', { params: { status } }) }
