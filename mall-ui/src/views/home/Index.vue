<template>
  <div class="home">
    <!-- 轮播区 -->
    <el-carousel height="420px" :interval="5000">
      <el-carousel-item v-for="b in banners" :key="b">
        <div class="banner" :style="{background: b.bg}">{{ b.text }}</div>
      </el-carousel-item>
    </el-carousel>

    <!-- 分类商品区 -->
    <section class="container" style="padding:40px 0">
      <h2 class="section-title">热门分类</h2>
      <div class="category-grid">
        <div v-for="c in categories" :key="c.id" class="category-card card"
          @click="$router.push(`/product/list?categoryId=${c.id}`)">
          <span>{{ c.name }}</span>
        </div>
      </div>
    </section>

    <!-- 秒杀入口 -->
    <section class="container" style="padding:20px 0">
      <div class="seckill-banner card flex-center" @click="$router.push('/seckill')">
        <h2>限时秒杀</h2>
        <p>每日10点准时开抢，超值低价不容错过</p>
        <el-button type="danger" size="large" round>立即抢购</el-button>
      </div>
    </section>

    <!-- 推荐商品 -->
    <section class="container" style="padding:40px 0">
      <h2 class="section-title">为你推荐</h2>
      <div class="product-grid">
        <div v-for="p in products" :key="p.id" class="product-card card"
          @click="$router.push(`/product/${p.id}`)">
          <el-image :src="p.mainImage" fit="cover" style="width:100%;height:220px" lazy>
            <template #error><div class="img-placeholder">暂无图片</div></template>
          </el-image>
          <div class="product-info">
            <div class="product-name text-ellipsis-2">{{ p.spuName }}</div>
            <div class="flex-between" style="margin-top:12px">
              <span class="price" style="font-size:20px">{{ p.minPrice || 0 }}</span>
              <span style="color:var(--text-secondary);font-size:12px">已售 {{ p.sales }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCategoryTree, getSpuPage } from '@/api/product'

const banners = [
  { bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', text: '618年中大促 全场低至5折' },
  { bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', text: '新品首发 限时特惠' },
  { bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', text: '数码狂欢节 爆款直降' },
]
const categories = ref([])
const products = ref([])

onMounted(async () => {
  try {
    const catRes = await getCategoryTree()
    categories.value = (catRes.data || []).slice(0, 8)
  } catch {}
  try {
    const prodRes = await getSpuPage({ pageNum: 1, pageSize: 8, orderBy: 'sales' })
    products.value = (prodRes.data?.records || [])
  } catch {}
})
</script>

<style scoped lang="scss">
.banner { height: 100%; display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 36px; font-weight: 700; }
.section-title { font-size: 24px; font-weight: 600; margin-bottom: 24px; }
.category-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.category-card { height: 80px; display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 500; cursor: pointer; transition: all .2s;
  &:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,.12); } }
.seckill-banner { height: 180px; background: linear-gradient(135deg, #f7971e, #ffd200);
  flex-direction: column; gap: 12px; color: #fff; cursor: pointer; margin: 20px 0; }
.product-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.product-card { overflow: hidden; cursor: pointer; transition: all .3s;
  &:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,.12); } }
.product-info { padding: 12px 16px 16px; }
.img-placeholder { width: 100%; height: 220px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; }
</style>
