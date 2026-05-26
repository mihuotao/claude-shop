<template>
  <div class="container" style="padding:30px 0">
    <div class="seckill-header card flex-center" style="flex-direction:column;padding:40px;margin-bottom:24px;
      background:linear-gradient(135deg,#f7971e,#ffd200);color:#fff">
      <h1 style="font-size:28px;margin-bottom:8px">限时秒杀</h1>
      <p style="margin-bottom:16px">每日10点准时开抢，超值低价不容错过</p>
      <div class="flex" style="gap:8px">
        <span class="countdown-box">{{ hours }}</span>
        <span style="font-size:24px">:</span>
        <span class="countdown-box">{{ minutes }}</span>
        <span style="font-size:24px">:</span>
        <span class="countdown-box">{{ seconds }}</span>
      </div>
    </div>
    <div class="product-grid" v-if="products.length">
      <div v-for="p in products" :key="p.id" class="product-card card" @click="$router.push(`/product/${p.id}`)">
        <div class="seckill-tag">秒杀</div>
        <el-image :src="p.mainImage" fit="cover" style="width:100%;height:220px" lazy>
          <template #error><div class="img-placeholder">暂无图片</div></template>
        </el-image>
        <div class="product-info">
          <div class="text-ellipsis-2" style="margin-bottom:12px">{{ p.spuName }}</div>
          <div class="flex-between">
            <div>
              <span class="price" style="font-size:20px">{{ p.seckillPrice || p.minPrice }}</span>
              <span style="margin-left:8px;color:var(--text-secondary);text-decoration:line-through;font-size:13px">{{ p.minPrice }}</span>
            </div>
            <el-button type="danger" size="small" round>立即抢购</el-button>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="card flex-center" style="padding:80px 0;color:var(--text-secondary)">
      暂无秒杀活动，敬请期待
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getSpuPage } from '@/api/product'

const products = ref([])
const hours = ref('00')
const minutes = ref('00')
const seconds = ref('00')
let timer = null

function calcRemaining() {
  const now = new Date()
  const target = new Date(now)
  target.setHours(10, 0, 0, 0)
  if (now > target) target.setDate(target.getDate() + 1)
  const diff = Math.max(0, target - now)
  const h = Math.floor(diff / 3600000)
  const m = Math.floor((diff % 3600000) / 60000)
  const s = Math.floor((diff % 60000) / 1000)
  hours.value = String(h).padStart(2, '0')
  minutes.value = String(m).padStart(2, '0')
  seconds.value = String(s).padStart(2, '0')
}

onMounted(async () => {
  calcRemaining()
  timer = setInterval(calcRemaining, 1000)
  try {
    const res = await getSpuPage({ pageNum: 1, pageSize: 8, orderBy: 'sales' })
    products.value = res.data?.records || []
  } catch {}
})

onUnmounted(() => clearInterval(timer))
</script>

<style scoped lang="scss">
.countdown-box { background: rgba(0,0,0,.3); padding: 4px 12px; border-radius: 6px;
  font-size: 24px; font-weight: 700; font-family: monospace; }
.product-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.product-card { overflow: hidden; cursor: pointer; transition: all .3s; position: relative;
  &:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,.12); } }
.seckill-tag { position: absolute; top: 8px; left: 8px; background: var(--primary);
  color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 12px; z-index: 1; }
.product-info { padding: 12px 16px 16px; }
.img-placeholder { width: 100%; height: 220px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; }
</style>
