<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-header">My-Mall 后台</div>
      <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item index="/admin"><el-icon><Odometer /></el-icon> 仪表盘</el-menu-item>
        <el-menu-item index="/admin/product/list"><el-icon><Goods /></el-icon> 商品管理</el-menu-item>
        <el-menu-item index="/admin/order/list"><el-icon><Document /></el-icon> 订单管理</el-menu-item>
        <el-menu-item index="/admin/user/list"><el-icon><User /></el-icon> 用户管理</el-menu-item>
        <el-menu-item index="/admin/inventory/list"><el-icon><Box /></el-icon> 库存管理</el-menu-item>
        <el-menu-item index="/admin/coupon/list"><el-icon><Ticket /></el-icon> 优惠券管理</el-menu-item>
        <el-menu-item index="/admin/seckill/config"><el-icon><Timer /></el-icon> 秒杀配置</el-menu-item>
      </el-menu>
    </aside>
    <div class="admin-main">
      <header class="admin-header flex-between">
        <h3>{{ route.meta.title }}</h3>
        <div class="flex" style="gap:12px;align-items:center">
          <el-button @click="$router.push('/')">回商城</el-button>
          <span>{{ auth.user?.username }}</span>
        </div>
      </header>
      <div class="admin-content"><router-view /></div>
    </div>
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
const route = useRoute()
const auth = useAuthStore()
</script>

<style scoped lang="scss">
.admin-layout { display: flex; min-height: 100vh; }
.sidebar { width: 220px; background: #304156; min-height: 100vh; }
.sidebar-header { height: 60px; display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 18px; font-weight: 600; }
.admin-main { flex: 1; background: #f0f2f5; }
.admin-header { height: 56px; background: #fff; padding: 0 24px; box-shadow: 0 1px 4px rgba(0,0,0,.08); }
.admin-content { padding: 24px; }
</style>
