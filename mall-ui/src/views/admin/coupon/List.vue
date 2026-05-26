<script setup>
import { onMounted } from 'vue'
import { useAdminCoupons } from '@/composables/useAdminCoupons'
import CouponToolbar from './components/CouponToolbar.vue'
import CouponTable from './components/CouponTable.vue'
import CouponFormDialog from './components/CouponFormDialog.vue'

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
} = useAdminCoupons()

onMounted(fetchData)
</script>

<template>
  <div>
    <CouponToolbar v-model:keyword="keyword" @search="fetchData" @create="openCreate" />
    <div class="card" style="padding:20px">
      <CouponTable :rows="list" :loading="loading" @edit="openEdit" @remove="remove" />
      <el-pagination v-if="total > 0" style="margin-top:20px;justify-content:center"
        v-model:current-page="pageNum" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="fetchData" />
    </div>

    <CouponFormDialog v-model="dialogVisible" :form="form" :is-edit="isEdit" @save="save" />
  </div>
</template>
