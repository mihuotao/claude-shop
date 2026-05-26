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
  isEdit: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue', 'save'])

const closeDialog = () => emit('update:modelValue', false)
</script>

<template>
  <el-dialog :model-value="props.modelValue" :title="props.isEdit ? '编辑秒杀活动' : '新增秒杀活动'" width="520px" @close="closeDialog">
    <el-form :model="props.form" label-width="100px">
      <el-form-item label="活动名称"><el-input v-model="props.form.name" /></el-form-item>
      <el-form-item label="SPU ID"><el-input-number v-model="props.form.spuId" :min="1" style="width:100%" /></el-form-item>
      <el-form-item label="SKU ID"><el-input-number v-model="props.form.skuId" :min="1" style="width:100%" /></el-form-item>
      <el-form-item label="秒杀价格"><el-input-number v-model="props.form.seckillPrice" :min="0" :precision="2" style="width:100%" /></el-form-item>
      <el-form-item label="秒杀库存"><el-input-number v-model="props.form.stock" :min="1" style="width:100%" /></el-form-item>
      <el-form-item label="每人限购"><el-input-number v-model="props.form.limitPerUser" :min="1" style="width:100%" /></el-form-item>
      <el-form-item label="开始时间"><el-date-picker v-model="props.form.startTime" type="datetime" style="width:100%" /></el-form-item>
      <el-form-item label="结束时间"><el-date-picker v-model="props.form.endTime" type="datetime" style="width:100%" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="emit('save')">保存</el-button>
    </template>
  </el-dialog>
</template>
