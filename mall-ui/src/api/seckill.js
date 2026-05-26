import request from '@/utils/request'

export function executeSeckill(activityId, skuId) {
  return request.post('/seckill/execute', null, { params: { activityId, skuId } })
}
