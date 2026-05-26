<script setup>
import { onMounted } from 'vue'
import { useAdminSeckill } from '@/composables/useAdminSeckill'
import SeckillToolbar from './components/SeckillToolbar.vue'
import SeckillTable from './components/SeckillTable.vue'
import SeckillFormDialog from './components/SeckillFormDialog.vue'

const {
  keyword,
  list,
  total,
  pageNum,
  pageSize,
  loading,
  dialogVisible,
  isEdit,
  form,
  fetchData,
  openCreate,
  openEdit,
  save,
  remove,
} = useAdminSeckill()

onMounted(fetchData)
</script>

<template>
  <div>
    <SeckillToolbar v-model:keyword="keyword" @search="fetchData" @create="openCreate" />
    <div class="card" style="padding:20px">
      <SeckillTable :rows="list" :loading="loading" @edit="openEdit" @remove="remove" />
      <el-pagination v-if="total > 0" style="margin-top:20px;justify-content:center"
        v-model:current-page="pageNum" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="fetchData" />
    </div>

    <SeckillFormDialog v-model="dialogVisible" :form="form" :is-edit="isEdit" @save="save" />
  </div>
</template>
