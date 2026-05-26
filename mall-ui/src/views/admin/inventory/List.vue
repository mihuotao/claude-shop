<script setup>
import { onMounted } from 'vue'
import { useAdminInventory } from '@/composables/useAdminInventory'
import InventoryToolbar from './components/InventoryToolbar.vue'
import InventoryTable from './components/InventoryTable.vue'
import InventoryFormDialog from './components/InventoryFormDialog.vue'
import InventoryAdjustDialog from './components/InventoryAdjustDialog.vue'

const {
  keyword,
  list,
  total,
  pageNum,
  pageSize,
  loading,
  dialogVisible,
  adjustVisible,
  isEdit,
  form,
  adjustForm,
  fetchData,
  openCreate,
  openEdit,
  save,
  openAdjust,
  saveAdjust,
  remove,
} = useAdminInventory()

onMounted(fetchData)
</script>

<template>
  <div>
    <InventoryToolbar v-model:keyword="keyword" @search="fetchData" @create="openCreate" />
    <div class="card" style="padding:20px">
      <InventoryTable :rows="list" :loading="loading" @edit="openEdit" @adjust="openAdjust" @remove="remove" />
      <el-pagination v-if="total > 0" style="margin-top:20px;justify-content:center"
        v-model:current-page="pageNum" :page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="fetchData" />
    </div>

    <InventoryFormDialog v-model="dialogVisible" :form="form" :is-edit="isEdit" @save="save" />
    <InventoryAdjustDialog v-model="adjustVisible" :form="adjustForm" @save="saveAdjust" />
  </div>
</template>
