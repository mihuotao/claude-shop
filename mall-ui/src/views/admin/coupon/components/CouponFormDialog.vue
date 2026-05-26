<script setup>
import { computed } from 'vue'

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

const showMaxDiscount = computed(() => props.form.type === 2)
</script>

<template>
  <el-dialog :model-value="props.modelValue" :title="props.isEdit ? '编辑优惠券' : '新增优惠券'" width="520px" @close="closeDialog">
    <el-form :model="props.form" label-width="100px">
      <el-form-item label="优惠券名称"><el-input v-model="props.form.name" /></el-form-item>
      <el-form-item label="优惠类型">
        <el-radio-group v-model="props.form.type">
          <el-radio :value="1">满减</el-radio>
          <el-radio :value="2">折扣</el-radio>
          <el-radio :value="3">立减</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="优惠值"><el-input-number v-model="props.form.faceValue" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="使用门槛"><el-input-number v-model="props.form.threshold" :min="0" :precision="2" /></el-form-item>
      <el-form-item v-if="showMaxDiscount" label="最大折扣"><el-input-number v-model="props.form.maxDiscount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="发放总量"><el-input-number v-model="props.form.totalQuantity" :min="1" /></el-form-item>
      <el-form-item label="每人限领"><el-input-number v-model="props.form.perUserLimit" :min="1" /></el-form-item>
      <el-form-item label="有效天数"><el-input-number v-model="props.form.validDays" :min="1" /></el-form-item>
      <el-form-item label="开始时间"><el-date-picker v-model="props.form.startTime" type="datetime" style="width:100%" /></el-form-item>
      <el-form-item label="结束时间"><el-date-picker v-model="props.form.endTime" type="datetime" style="width:100%" /></el-form-item>
      <el-form-item label="启用"><el-switch v-model="props.form.status" :active-value="1" :inactive-value="0" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="emit('save')">保存</el-button>
    </template>
  </el-dialog>
</template>
