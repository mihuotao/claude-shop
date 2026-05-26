import request from '@/utils/request'

export function searchProducts(params) { return request.get('/search/product', { params }) }
