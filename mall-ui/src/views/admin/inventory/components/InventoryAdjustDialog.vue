<script setup>
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  form: {
    type: Object,
    required: true,
  },
})

const emit = defineEmits(['update:modelValue', 'save'])

const closeDialog = () => emit('update:modelValue', false)
</script>

<template>
  <el-dialog :model-value="props.modelValue" title="调整库存" width="420px" @close="closeDialog">
    <el-form :model="props.form" label-width="100px">
      <el-form-item label="SKU编码"><span>{{ props.form.skuCode }}</span></el-form-item>
      <el-form-item label="当前可用库存"><span>{{ props.form.availableStock }}</span></el-form-item>
      <el-form-item label="调整数量"><el-input-number v-model="props.form.delta" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="emit('save')">确认</el-button>
    </template>
  </el-dialog>
</template>
