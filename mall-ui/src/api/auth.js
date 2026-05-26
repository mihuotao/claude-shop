import request from '@/utils/request'

export function loginApi(data) { return request.post('/auth/login', data) }
export function registerApi(data) { return request.post('/auth/register', data) }
export function refreshApi(token) { return request.post('/auth/refresh', null, { headers: { Authorization: `Bearer ${token}` } }) }
export function logoutApi() { return request.post('/auth/logout') }
