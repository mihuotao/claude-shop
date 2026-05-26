import request from '@/utils/request'

export function getMemberInfo(id) { return request.get(`/user/member/${id}`) }
export function getProfile(memberId) { return request.get(`/user/profile/${memberId}`) }
export function updateProfile(data) { return request.put('/user/profile/update', data) }
export function getAddressList() { return request.get('/user/address/list') }
export function getDefaultAddress() { return request.get('/user/address/default') }
export function saveAddress(data) { return request.post('/user/address', data) }
export function updateAddress(id, data) { return request.put(`/user/address/${id}`, data) }
export function deleteAddress(id) { return request.delete(`/user/address/${id}`) }
export function setDefaultAddress(id) { return request.put(`/user/address/${id}/default`) }
export function getOrderSummary(memberId) { return request.get(`/order/my/summary/${memberId}`) }
export function getMyOrders(memberId, status, page, size) {
  return request.get(`/order/my/list/${memberId}`, { params: { status, page, size } })
}
