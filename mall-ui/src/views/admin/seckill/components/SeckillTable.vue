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

const statusLabel = (status) => {
  if (status === 0) return { label: '未开始', type: 'info' }
  if (status === 1) return { label: '进行中', type: 'success' }
  return { label: '已结束', type: 'warning' }
}
</script>

<template>
  <el-table :data="props.rows" stripe v-loading="props.loading" empty-text="暂无数据">
    <el-table-column prop="id" label="ID" width="80" />
    <el-table-column prop="name" label="活动名称" min-width="160" show-overflow-tooltip />
    <el-table-column prop="spuName" label="商品名称" min-width="160" show-overflow-tooltip />
    <el-table-column label="秒杀价" width="110">
      <template #default="{ row }"><span class="price" style="color:var(--primary)">{{ row.seckillPrice }}</span></template>
    </el-table-column>
    <el-table-column prop="stock" label="秒杀库存" width="100" />
    <el-table-column prop="limitPerUser" label="限购数" width="80" />
    <el-table-column label="状态" width="100">
      <template #default="{ row }">
        <el-tag :type="statusLabel(row.status).type" size="small">
          {{ statusLabel(row.status).label }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column label="活动时间" width="320">
      <template #default="{ row }">{{ row.startTime }} ~ {{ row.endTime }}</template>
    </el-table-column>
    <el-table-column label="操作" width="140">
      <template #default="{ row }">
        <el-button link type="primary" size="small" @click="emit('edit', row)">编辑</el-button>
        <el-button link type="danger" size="small" @click="emit('remove', row)">删除</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
