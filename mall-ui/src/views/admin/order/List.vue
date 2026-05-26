<template>
  <div>
    <div class="flex-between" style="margin-bottom:20px">
      <div class="flex" style="gap:12px">
        <el-input v-model="orderNo" placeholder="订单号" clearable style="width:200px" @keyup.enter="fetchData" />
        <el-select v-model="status" placeholder="订单状态" clearable style="width:140px" @change="fetchData">
          <el-option label="待支付" :value="1" />
          <el-option label="待发货" :value="2" />
          <el-option label="待收货" :value="3" />
          <el-option label="已完成" :value="4" />
          <el-option label="已取消" :value="5" />
          <el-option label="退款中" :value="6" />
          <el-option label="已退款" :value="7" />
        </el-select>
        <el-button type="primary" @click="fetchData">查询</el-button>
      </div>
    </div>
    <div class="card" style="padding:20px">
      <el-table :data="list" stripe v-loading="loading" empty-text="暂无数据">
        <el-table-column prop="orderNo" label="订单号" width="180" show-overflow-tooltip />
        <el-table-column prop="contactName" label="收货人" width="100" />
        <el-table-column prop="totalAmount" label="订单金额" width="110">
          <template #default="{ row }"><span class="price">{{ row.totalAmount }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/order/${row.id}`)">详情</el-button>
            <el-button v-if="row.status === 2" link type="primary" size="small" @click="handleShip(row)">发货</el-button>
            <el-button v-if="row.status === 6" link type="warning" size="small" @click="handleRefund(row)">处理退款</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-if="total > 0" style="margin-top:20px;justify-content:center"
        v-model:current-page="pageNum" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="fetchData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrderPage } from '@/api/order'
import { updateOrderStatus } from '@/api/admin'

const orderNo = ref('')
const status = ref(null)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const statusMap = { 1: '待支付', 2: '待发货', 3: '待收货', 4: '已完成', 5: '已取消', 6: '退款中', 7: '已退款' }
function statusText(s) { return statusMap[s] || '未知' }
function statusTag(s) {
  if (s === 1) return 'danger'
  if (s === 2 || s === 3) return 'warning'
  if (s === 4) return 'success'
  return 'info'
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getOrderPage({ pageNum: pageNum.value, pageSize: pageSize.value, status: status.value, orderNo: orderNo.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}

async function handleShip(row) {
  try {
    await updateOrderStatus(row.id, 3)
    ElMessage.success('发货成功')
    fetchData()
  } catch {}
}

async function handleRefund(row) {
  try {
    await updateOrderStatus(row.id, 7)
    ElMessage.success('退款处理完成')
    fetchData()
  } catch {}
}

onMounted(fetchData)
</script>
