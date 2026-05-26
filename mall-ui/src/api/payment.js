import request from '@/utils/request'

export function createPayment(params) { return request.post('/payment/create', null, { params }) }
export function getPaymentByOrderNo(orderNo) { return request.get(`/payment/order/${orderNo}`) }
export function payOrder(payNo) { return request.post(`/payment/pay/${payNo}`) }
