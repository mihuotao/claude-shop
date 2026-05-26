<script setup>
const props = defineProps({
  rows: {
    type: Array,
    default: () => [],
  },
  loading: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['edit', 'adjust', 'remove'])
</script>

<template>
  <el-table :data="props.rows" stripe v-loading="props.loading" empty-text="暂无数据">
    <el-table-column prop="skuCode" label="SKU编码" width="160" show-overflow-tooltip />
    <el-table-column prop="skuName" label="SKU名称" min-width="180" show-overflow-tooltip />
    <el-table-column prop="spuName" label="SPU名称" min-width="160" show-overflow-tooltip />
    <el-table-column prop="totalStock" label="总库存" width="90" />
    <el-table-column prop="availableStock" label="可用库存" width="90" />
    <el-table-column prop="lockedStock" label="锁定库存" width="90" />
    <el-table-column prop="soldStock" label="已售" width="80" />
    <el-table-column label="库存状态" width="100">
      <template #default="{ row }">
        <el-tag v-if="row.availableStock <= 0" type="danger" size="small">缺货</el-tag>
        <el-tag v-else-if="row.availableStock < 10" type="warning" size="small">低库存</el-tag>
        <el-tag v-else type="success" size="small">正常</el-tag>
      </template>
    </el-table-column>
    <el-table-column label="操作" width="200">
      <template #default="{ row }">
        <el-button link type="primary" size="small" @click="emit('edit', row)">编辑</el-button>
        <el-button link type="primary" size="small" @click="emit('adjust', row)">调整库存</el-button>
        <el-button link type="danger" size="small" @click="emit('remove', row)">删除</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
