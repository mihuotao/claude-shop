<template>
  <div>
    <el-row :gutter="20" style="margin-bottom:20px">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <div class="card stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{color: card.color}">{{ card.value }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card" style="padding:20px">
          <h4 style="margin-bottom:16px">今日概览</h4>
          <div v-for="item in todayStats" :key="item.label" class="flex-between" style="padding:8px 0;border-bottom:1px solid #f5f5f5">
            <span>{{ item.label }}</span>
            <b>{{ item.value }}</b>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card" style="padding:20px">
          <h4 style="margin-bottom:16px">待处理事项</h4>
          <div v-for="item in todos" :key="item.label" class="flex-between" style="padding:8px 0;border-bottom:1px solid #f5f5f5">
            <span>{{ item.label }}</span>
            <el-tag size="small" type="warning">{{ item.value }}</el-tag>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const cards = ref([
  { label: '订单总额（今日）', value: '¥12,580', color: 'var(--primary)' },
  { label: '订单数（今日）', value: '128', color: '#409eff' },
  { label: '新增用户（今日）', value: '36', color: '#67c23a' },
  { label: '在售商品', value: '1,256', color: '#e6a23c' },
])

const todayStats = ref([
  { label: '支付成功订单', value: '112' },
  { label: '待发货订单', value: '23' },
  { label: '售后/退款', value: '5' },
  { label: '新增评价', value: '48' },
])

const todos = ref([
  { label: '待审核商品', value: '3' },
  { label: '待处理退款', value: '5' },
  { label: '待发货订单', value: '23' },
  { label: '待回复咨询', value: '8' },
])

onMounted(async () => {
  // try { const res = await getDashboard(); /* update cards */ } catch {}
})
</script>

<style scoped lang="scss">
.stat-card { padding: 24px; }
.stat-label { color: var(--text-secondary); font-size: 14px; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: 700; }
</style>
