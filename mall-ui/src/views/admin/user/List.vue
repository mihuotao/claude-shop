<script setup>
import { onMounted } from 'vue'
import { useAdminUsers } from '@/composables/useAdminUsers'
import UserToolbar from './components/UserToolbar.vue'
import UserTable from './components/UserTable.vue'
import UserFormDialog from './components/UserFormDialog.vue'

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
  toggleStatus,
} = useAdminUsers()

onMounted(fetchData)
</script>

<template>
  <div>
    <UserToolbar v-model:keyword="keyword" @search="fetchData" @create="openCreate" />
    <div class="card" style="padding:20px">
      <UserTable :rows="list" :loading="loading" @edit="openEdit" @toggle="toggleStatus" @remove="remove" />
      <el-pagination v-if="total > 0" style="margin-top:20px;justify-content:center"
        v-model:current-page="pageNum" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="fetchData" />
    </div>
    <UserFormDialog v-model="dialogVisible" :form="form" :is-edit="isEdit" @save="save" />
  </div>
</template>
