<script setup>
import { computed } from 'vue'

const props = defineProps({
  keyword: {
    type: String,
    default: '',
  },
})

const emit = defineEmits(['update:keyword', 'search', 'create'])

const localKeyword = computed({
  get: () => props.keyword,
  set: value => emit('update:keyword', value),
})
</script>

<template>
  <div class="flex-between" style="margin-bottom:20px">
    <div class="flex" style="gap:12px">
      <el-input v-model="localKeyword" placeholder="SKU编码/名称" clearable style="width:220px" @keyup.enter="emit('search')" />
      <el-button type="primary" @click="emit('search')">搜索</el-button>
    </div>
    <el-button type="primary" @click="emit('create')">新增库存</el-button>
  </div>
</template>
