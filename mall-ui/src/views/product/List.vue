<template>
  <div class="container" style="padding: 30px 0">
    <div class="flex-between" style="margin-bottom:20px">
      <div class="flex" style="gap:12px">
        <el-input v-model="keyword" placeholder="搜索商品" clearable style="width:300px" @keyup.enter="search" />
        <el-button type="primary" @click="search">搜索</el-button>
      </div>
      <el-radio-group v-model="orderBy" @change="search" size="small">
        <el-radio-button value="">综合</el-radio-button>
        <el-radio-button value="sales">销量</el-radio-button>
      </el-radio-group>
    </div>
    <div class="product-grid">
      <div v-for="p in list" :key="p.id" class="product-card card"
        @click="$router.push(`/product/${p.id}`)">
        <el-image :src="p.mainImage" fit="cover" style="width:100%;height:240px" lazy>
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
    <div v-if="list.length === 0" class="flex-center" style="padding:80px 0;color:var(--text-secondary)">
      暂无商品
    </div>
    <el-pagination v-if="total > 0" style="margin-top:24px;justify-content:center"
      v-model:current-page="pageNum" :page-size="pageSize" :total="total"
      layout="prev, pager, next" @current-change="search" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getSpuPage } from '@/api/product'

const route = useRoute()
const keyword = ref(route.query.keyword || '')
const orderBy = ref('')
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

const search = async () => {
  try {
    const res = await getSpuPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value, orderBy: orderBy.value, categoryId: route.query.categoryId })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {}
}
onMounted(search)
</script>

<style scoped lang="scss">
.product-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.product-card { overflow: hidden; cursor: pointer; transition: all .3s;
  &:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,.12); } }
.product-info { padding: 12px 16px 16px; }
.img-placeholder { width: 100%; height: 240px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; }
</style>
