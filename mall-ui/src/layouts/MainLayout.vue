<template>
  <div class="main-layout">
    <header class="header">
      <div class="container flex-between" style="height:100%">
        <div class="flex" style="gap:40px;align-items:center">
          <router-link to="/" class="logo">My-Mall</router-link>
          <nav class="nav">
            <router-link to="/">首页</router-link>
            <router-link to="/product/list">全部商品</router-link>
            <router-link to="/seckill">秒杀</router-link>
          </nav>
        </div>
        <div class="flex" style="gap:16px;align-items:center">
          <el-input v-model="keyword" placeholder="搜索商品" size="large" style="width:260px"
            @keyup.enter="goSearch" clearable>
            <template #append><el-button @click="goSearch" :icon="SearchIcon" /></template>
          </el-input>
          <template v-if="auth.isLoggedIn">
            <el-badge :value="cart.totalCount" :hidden="!cart.totalCount">
              <el-button circle :icon="ShoppingCartIcon" @click="$router.push('/cart')" />
            </el-badge>
            <el-dropdown>
              <span class="user-link">{{ auth.user?.nickname || auth.user?.username }}</span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/user/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/order/list')">我的订单</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/user/coupon')">我的优惠券</el-dropdown-item>
                  <el-dropdown-item v-if="auth.isAdmin" divided @click="$router.push('/admin')">管理后台</el-dropdown-item>
                  <el-dropdown-item divided @click="auth.logout()">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>
    <main class="main"><router-view /></main>
    <footer class="footer">
      <div class="container" style="text-align:center;color:var(--text-secondary)">
        © 2026 My-Mall 企业级微服务商城
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search as SearchIcon, ShoppingCart as ShoppingCartIcon } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const auth = useAuthStore()
const cart = useCartStore()
const keyword = ref('')

function goSearch() {
  if (keyword.value.trim()) {
    router.push({ path: '/product/list', query: { keyword: keyword.value.trim() } })
  }
}
</script>

<style scoped lang="scss">
.header {
  height: 64px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
  position: sticky;
  top: 0;
  z-index: 100;
}
.logo { font-size: 22px; font-weight: 700; color: var(--primary); }
.nav a { margin-right: 24px; font-size: 15px; transition: color .2s; &:hover { color: var(--primary); } }
.user-link { cursor: pointer; color: var(--primary); }
.main { min-height: calc(100vh - 134px); }
.footer { height: 70px; display: flex; align-items: center; background: #fff; margin-top: 40px; }
</style>
