<template>
  <div class="container" style="padding:30px 0;max-width:900px">
    <h2 style="margin-bottom:24px">订单结算</h2>

    <!-- 收货地址 -->
    <div class="card" style="padding:20px;margin-bottom:16px">
      <h3 style="margin-bottom:12px;font-size:15px">收货地址</h3>
      <div v-if="address">
        <div style="margin-bottom:4px">
          <b>{{ address.contactName }}</b>
          <span style="margin-left:12px;color:var(--text-secondary)">{{ address.contactPhone }}</span>
          <el-tag v-if="address.isDefault" type="danger" size="small" style="margin-left:8px">默认</el-tag>
        </div>
        <div style="color:var(--text-secondary);font-size:14px">
          {{ address.province }}{{ address.city }}{{ address.district }} {{ address.detail }}
        </div>
      </div>
      <div v-else style="color:var(--text-secondary)">
        暂无地址，请先
        <el-button link type="primary" @click="$router.push('/user/address')">添加收货地址</el-button>
      </div>
    </div>

    <!-- 商品列表 -->
    <div class="card" style="padding:20px;margin-bottom:16px">
      <h3 style="margin-bottom:12px;font-size:15px">商品信息</h3>
      <div v-for="item in cart.checkedItems" :key="item.skuId" class="flex" style="padding:12px 0;border-bottom:1px solid #f5f5f5">
        <el-image :src="item.image" style="width:64px;height:64px;border-radius:4px" fit="cover">
          <template #error><div class="img-placeholder">无图</div></template>
        </el-image>
        <div style="flex:1;margin-left:12px">
          <div>{{ item.name }}</div>
          <div class="flex-between" style="margin-top:8px">
            <span class="price">{{ item.price }}</span>
            <span style="color:var(--text-secondary)">x{{ item.quantity }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 优惠券 -->
    <div class="card" style="padding:20px;margin-bottom:16px">
      <h3 style="margin-bottom:12px;font-size:15px">优惠券</h3>
      <div v-if="coupons.length">
        <el-radio-group v-model="selectedCouponId">
          <el-radio :value="null" style="display:block;margin-bottom:8px">不使用优惠券</el-radio>
          <el-radio v-for="c in coupons" :key="c.id" :value="c.id" style="display:block;margin-bottom:8px">
            {{ c.name }}（{{ c.discountType === 1 ? `满减 ¥${c.discountValue}` : `${c.discountValue}折` }}）
          </el-radio>
        </el-radio-group>
      </div>
      <div v-else style="color:var(--text-secondary)">暂无可用优惠券</div>
    </div>

    <!-- 结算栏 -->
    <div class="card flex-between" style="padding:20px;position:sticky;bottom:0">
      <div>
        共 <b>{{ cart.checkedItems.length }}</b> 件商品，
        合计：<span class="price" style="font-size:24px">{{ cart.checkedAmount.toFixed(2) }}</span>
        <span v-if="discountAmount" style="margin-left:8px;color:var(--text-secondary)">已优惠 ¥{{ discountAmount }}</span>
      </div>
      <el-button type="danger" size="large" @click="submitOrder" :loading="submitting" :disabled="!address">
        提交订单
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import { createOrder } from '@/api/order'
import { getDefaultAddress } from '@/api/user'
import { getUserCoupons } from '@/api/coupon'

const router = useRouter()
const cart = useCartStore()
const address = ref(null)
const coupons = ref([])
const selectedCouponId = ref(null)
const discountAmount = ref(0)
const submitting = ref(false)

onMounted(async () => {
  try {
    const addrRes = await getDefaultAddress()
    address.value = addrRes.data
  } catch {}
  try {
    const couponRes = await getUserCoupons(0)
    coupons.value = couponRes.data || []
  } catch {}
})

async function submitOrder() {
  if (!address.value) return ElMessage.warning('请选择收货地址')
  if (!cart.checkedItems.length) return ElMessage.warning('请选择商品')
  submitting.value = true
  try {
    const orderItems = cart.checkedItems.map(item => ({
      skuId: item.skuId, quantity: item.quantity, price: item.price,
    }))
    await createOrder({
      items: orderItems,
      addressId: address.value.id,
      couponId: selectedCouponId.value,
      totalAmount: cart.checkedAmount,
    })
    ElMessage.success('下单成功')
    cart.clearChecked()
    router.push('/order/list')
  } catch {} finally { submitting.value = false }
}
</script>

<style scoped lang="scss">
.img-placeholder { width: 64px; height: 64px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 10px; }
</style>
