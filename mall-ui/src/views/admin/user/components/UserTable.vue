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

const emit = defineEmits(['edit', 'toggle', 'remove'])
</script>

<template>
  <el-table :data="props.rows" stripe v-loading="props.loading" empty-text="暂无数据">
    <el-table-column prop="id" label="ID" width="80" />
    <el-table-column prop="username" label="用户名" width="140" />
    <el-table-column prop="nickname" label="昵称" width="140" />
    <el-table-column prop="phone" label="手机号" width="140" />
    <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
    <el-table-column label="状态" width="100">
      <template #default="{ row }">
        <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column prop="createTime" label="注册时间" width="170" />
    <el-table-column label="操作" width="180">
      <template #default="{ row }">
        <el-button link type="primary" size="small" @click="emit('edit', row)">编辑</el-button>
        <el-button v-if="row.status === 1" link type="danger" size="small" @click="emit('toggle', row)">禁用</el-button>
        <el-button v-else link type="success" size="small" @click="emit('toggle', row)">启用</el-button>
        <el-button link type="danger" size="small" @click="emit('remove', row)">删除</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
