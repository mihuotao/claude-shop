<template>
  <div class="container" style="padding:30px 0">
    <h2 style="margin-bottom:24px">我的购物车</h2>
    <div v-if="cart.items.length" class="card" style="padding:24px">
      <div class="cart-header">
        <el-checkbox v-model="allChecked" @change="cart.toggleAll($event)" style="margin-right:12px" />
        <span style="flex:1">商品信息</span>
        <span style="width:150px;text-align:center">单价</span>
        <span style="width:120px;text-align:center">数量</span>
        <span style="width:150px;text-align:center">小计</span>
        <span style="width:80px;text-align:center">操作</span>
      </div>
      <div v-for="item in cart.items" :key="item.skuId" class="cart-item">
        <el-checkbox v-model="item.checked" @change="cart.toggleCheck(item.skuId)" />
        <el-image :src="item.image" style="width:80px;height:80px;border-radius:4px;margin:0 12px" fit="cover">
          <template #error><div class="img-placeholder">无图</div></template>
        </el-image>
        <span class="text-ellipsis" style="flex:1">{{ item.name }}</span>
        <span class="price" style="width:150px;text-align:center">{{ item.price }}</span>
        <div style="width:120px;display:flex;justify-content:center">
          <el-input-number v-model="item.quantity" :min="1" :max="99" size="small" @change="cart.updateQuantity(item.skuId, $event)" />
        </div>
        <span class="price" style="width:150px;text-align:center;font-size:16px">{{ (item.price * item.quantity).toFixed(2) }}</span>
        <el-button type="danger" link style="width:80px" @click="cart.removeItem(item.skuId)">删除</el-button>
      </div>
      <div class="cart-footer">
        <div>
          <el-checkbox v-model="allChecked" @change="cart.toggleAll($event)">全选</el-checkbox>
          <el-button link style="margin-left:16px" @click="cart.clearChecked()">删除选中</el-button>
        </div>
        <div>
          <span style="margin-right:18px">已选 <b style="color:var(--primary)">{{ cart.checkedItems.length }}</b> 件</span>
          合计：<span class="price" style="font-size:24px;margin-left:8px">{{ cart.checkedAmount.toFixed(2) }}</span>
          <el-button type="danger" size="large" style="margin-left:24px" @click="checkout" :disabled="!cart.checkedItems.length">去结算</el-button>
        </div>
      </div>
    </div>
    <div v-else class="card flex-center" style="padding:80px 0;color:var(--text-secondary);flex-direction:column;gap:16px">
      <el-empty description="购物车是空的" />
      <el-button type="primary" @click="$router.push('/product/list')">去逛逛</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cart = useCartStore()

const allChecked = computed({
  get: () => cart.items.length > 0 && cart.items.every(i => i.checked),
  set: (val) => cart.toggleAll(val),
})

function checkout() {
  if (!cart.checkedItems.length) return
  router.push('/order/checkout')
}
</script>

<style scoped lang="scss">
.cart-header, .cart-footer { display: flex; align-items: center; justify-content: space-between;
  padding: 12px 0; color: var(--text-secondary); font-size: 14px; }
.cart-header { border-bottom: 1px solid #eee; }
.cart-item { display: flex; align-items: center; padding: 16px 0; border-bottom: 1px solid #f5f5f5; }
.cart-footer { border-top: 1px solid #eee; margin-top: 12px; padding-top: 16px;
  display: flex; align-items: center; justify-content: space-between; }
.img-placeholder { width: 80px; height: 80px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 12px; }
</style>
