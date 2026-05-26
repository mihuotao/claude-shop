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

const emit = defineEmits(['edit', 'remove'])

const typeLabel = (type) => {
  if (type === 1) return '满减'
  if (type === 2) return '折扣'
  if (type === 3) return '立减'
  return '-'
}
</script>

<template>
  <el-table :data="props.rows" stripe v-loading="props.loading" empty-text="暂无数据">
    <el-table-column prop="id" label="ID" width="80" />
    <el-table-column prop="name" label="优惠券名称" min-width="160" show-overflow-tooltip />
    <el-table-column label="类型" width="100">
      <template #default="{ row }">
        <el-tag size="small">{{ typeLabel(row.type) }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column prop="faceValue" label="优惠值" width="100" />
    <el-table-column prop="threshold" label="使用门槛" width="100">
      <template #default="{ row }"><span class="price">{{ row.threshold || 0 }}</span></template>
    </el-table-column>
    <el-table-column prop="totalQuantity" label="总量" width="80" />
    <el-table-column prop="issuedQuantity" label="已发放" width="80" />
    <el-table-column label="状态" width="100">
      <template #default="{ row }">
        <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column label="有效期" width="220">
      <template #default="{ row }">
        <span v-if="row.startTime || row.endTime">{{ row.startTime || '--' }} ~ {{ row.endTime || '--' }}</span>
        <span v-else>领取后 {{ row.validDays }} 天</span>
      </template>
    </el-table-column>
    <el-table-column label="操作" width="140">
      <template #default="{ row }">
        <el-button link type="primary" size="small" @click="emit('edit', row)">编辑</el-button>
        <el-button link type="danger" size="small" @click="emit('remove', row)">删除</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
