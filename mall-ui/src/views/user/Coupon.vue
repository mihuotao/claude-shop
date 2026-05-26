<template>
  <div class="container" style="padding:30px 0">
    <h2 style="margin-bottom:24px">我的优惠券</h2>
    <el-tabs v-model="status" @tab-change="fetchCoupons">
      <el-tab-pane label="未使用" name="0" />
      <el-tab-pane label="已使用" name="1" />
      <el-tab-pane label="已过期" name="2" />
    </el-tabs>
    <div v-if="coupons.length" class="coupon-grid">
      <div v-for="c in coupons" :key="c.id" class="coupon-card card">
        <div class="coupon-left">
          <div class="price" style="font-size:28px;color:var(--primary)">{{ c.discountValue }}</div>
          <div class="coupon-type">{{ c.discountType === 1 ? '满减券' : '折扣券' }}</div>
        </div>
        <div class="coupon-right">
          <div class="coupon-name">{{ c.name }}</div>
          <div style="color:var(--text-secondary);font-size:13px;margin:6px 0">{{ c.description }}</div>
          <div style="font-size:12px;color:var(--text-secondary)">
            有效期：{{ c.startTime }} ~ {{ c.endTime }}
          </div>
        </div>
        <el-tag v-if="c.status === 0" type="danger" effect="dark" class="coupon-status">可使用</el-tag>
        <el-tag v-else-if="c.status === 1" type="info" class="coupon-status">已使用</el-tag>
        <el-tag v-else type="info" class="coupon-status">已过期</el-tag>
      </div>
    </div>
    <div v-else class="card flex-center" style="padding:80px 0;color:var(--text-secondary)">暂无优惠券</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUserCoupons } from '@/api/coupon'

const status = ref('0')
const coupons = ref([])

async function fetchCoupons() {
  try {
    const res = await getUserCoupons(status.value)
    coupons.value = res.data || []
  } catch { coupons.value = [] }
}

onMounted(fetchCoupons)
</script>

<style scoped lang="scss">
.coupon-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.coupon-card { display: flex; padding: 20px; position: relative; overflow: hidden; }
.coupon-left { width: 120px; text-align: center; border-right: 1px dashed #ddd;
  display: flex; flex-direction: column; justify-content: center; padding-right: 16px; }
.coupon-right { flex: 1; padding-left: 16px; }
.coupon-name { font-size: 16px; font-weight: 600; }
.coupon-type { font-size: 12px; color: var(--text-secondary); margin-top: 4px; }
.coupon-status { position: absolute; top: 8px; right: 8px; }
</style>
