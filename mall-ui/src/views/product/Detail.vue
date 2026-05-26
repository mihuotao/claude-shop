<template>
  <div class="container" style="padding:30px 0">
    <div class="card" style="padding:24px;display:flex;gap:40px" v-if="spu">
      <el-image :src="spu.mainImage" style="width:460px;height:460px;border-radius:8px" fit="cover">
        <template #error><div style="width:100%;height:100%;background:#f5f5f5;display:flex;align-items:center;justify-content:center;color:#ccc">暂无图片</div></template>
      </el-image>
      <div style="flex:1">
        <h1 style="font-size:22px;margin-bottom:16px">{{ spu.spuName }}</h1>
        <div style="color:var(--text-secondary);margin-bottom:20px">{{ spu.description }}</div>
        <div style="background:#fff5f5;padding:16px;border-radius:8px;margin-bottom:20px">
          <span class="price" style="font-size:32px">{{ currentSku?.price || 0 }}</span>
          <span style="margin-left:12px;color:var(--text-secondary);text-decoration:line-through" v-if="currentSku?.marketPrice">
            ¥{{ currentSku.marketPrice }}
          </span>
        </div>
        <!-- SKU 选择 -->
        <div v-for="spec in specs" :key="spec.specName" style="margin-bottom:12px">
          <span style="color:var(--text-secondary);margin-right:12px">{{ spec.specName }}</span>
          <el-radio-group v-model="selectedSpecs[spec.specName]" size="small" @change="onSpecChange">
            <el-radio-button v-for="v in spec.values" :key="v" :value="v">{{ v }}</el-radio-button>
          </el-radio-group>
        </div>
        <div style="margin: 24px 0">
          <span style="color:var(--text-secondary);margin-right:12px">数量</span>
          <el-input-number v-model="quantity" :min="1" :max="99" />
        </div>
        <div style="display:flex;gap:12px;margin-top:24px">
          <el-button type="danger" size="large" @click="buyNow">立即购买</el-button>
          <el-button size="large" @click="addToCart">加入购物车</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSpuDetail, getSkuList } from '@/api/product'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()

const spu = ref(null)
const skus = ref([])
const currentSku = ref(null)
const specs = ref([])
const selectedSpecs = reactive({})
const quantity = ref(1)

onMounted(async () => {
  const id = route.params.id
  try {
    const [spuRes, skuRes] = await Promise.all([getSpuDetail(id), getSkuList(id)])
    spu.value = spuRes.data
    skus.value = skuRes.data || []
    if (skus.value.length > 0) {
      currentSku.value = skus.value[0]
      parseSpecs()
    }
  } catch {}
})

function parseSpecs() {
  const specMap = {}
  skus.value.forEach(sku => {
    if (sku.specs) {
      const obj = typeof sku.specs === 'string' ? JSON.parse(sku.specs) : sku.specs
      Object.entries(obj).forEach(([k, v]) => {
        if (!specMap[k]) specMap[k] = new Set()
        specMap[k].add(v)
      })
    }
  })
  specs.value = Object.entries(specMap).map(([name, values]) => ({
    specName: name, values: [...values],
  }))
  specs.value.forEach(s => { selectedSpecs[s.specName] = s.values[0] })
}

function onSpecChange() {
  const match = skus.value.find(sku => {
    if (!sku.specs) return false
    const obj = typeof sku.specs === 'string' ? JSON.parse(sku.specs) : sku.specs
    return Object.entries(selectedSpecs).every(([k, v]) => obj[k] === v)
  })
  if (match) currentSku.value = match
}

function buyNow() {
  if (!currentSku.value) return ElMessage.warning('请选择商品规格')
  cart.items = []
  cart.addItem({
    skuId: currentSku.value.id,
    name: currentSku.value.skuName,
    price: currentSku.value.price,
    image: currentSku.value.mainImage || spu.value?.mainImage,
    quantity: quantity.value,
  })
  router.push('/order/checkout')
}

function addToCart() {
  if (!currentSku.value) return ElMessage.warning('请选择商品规格')
  cart.addItem({
    skuId: currentSku.value.id,
    name: currentSku.value.skuName,
    price: currentSku.value.price,
    image: currentSku.value.mainImage || spu.value?.mainImage,
    quantity: quantity.value,
  })
  ElMessage.success('已加入购物车')
}
</script>
