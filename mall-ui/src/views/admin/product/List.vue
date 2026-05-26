<template>
  <div>
    <div class="flex-between" style="margin-bottom:20px">
      <div class="flex" style="gap:12px">
        <el-input v-model="keyword" placeholder="搜索商品名称" clearable style="width:240px" @keyup.enter="fetchData" />
        <el-button type="primary" @click="fetchData">搜索</el-button>
      </div>
    </div>
    <div class="card" style="padding:20px">
      <el-table :data="list" stripe v-loading="loading" empty-text="暂无数据">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品图片" width="100">
          <template #default="{ row }">
            <el-image :src="row.mainImage" style="width:60px;height:60px;border-radius:4px" fit="cover">
              <template #error><div class="img-pl">无图</div></template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="spuName" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="minPrice" label="价格" width="100">
          <template #default="{ row }"><span class="price">{{ row.minPrice || 0 }}</span></template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link :type="row.status === 1 ? 'warning' : 'success'" size="small" @click="toggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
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
import { getSpuPage } from '@/api/product'
import { updateProduct } from '@/api/admin'

const keyword = ref('')
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await getSpuPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}

function handleEdit(row) {
  ElMessage.info(`编辑商品：${row.spuName}`)
}

async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateProduct(row.id, { status: newStatus })
    row.status = newStatus
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  } catch {}
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.img-pl { width: 60px; height: 60px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 10px; }
</style>
