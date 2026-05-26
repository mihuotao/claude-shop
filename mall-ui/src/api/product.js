import request from '@/utils/request'

export function getCategoryTree() { return request.get('/product/category/tree') }
export function getSpuPage(params) { return request.post('/product/spu/page', params) }
export function getSpuDetail(id) { return request.get(`/product/spu/${id}`) }
export function getSkuList(spuId) { return request.get(`/product/sku/spu/${spuId}`) }
export function getSkuByCode(code) { return request.get(`/product/sku/code/${code}`) }
export function getBrandList() { return request.get('/product/brand/list') }
