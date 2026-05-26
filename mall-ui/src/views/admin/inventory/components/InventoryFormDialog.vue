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
  <el-dialog :model-value="props.modelValue" :title="props.isEdit ? '编辑库存' : '新增库存'" width="520px" @close="closeDialog">
    <el-form :model="props.form" label-width="100px">
      <el-form-item label="SKU ID">
        <el-input-number v-model="props.form.skuId" :min="1" style="width:100%" :disabled="props.isEdit" />
      </el-form-item>
      <el-form-item label="总库存">
        <el-input-number v-model="props.form.totalStock" :min="0" style="width:100%" />
      </el-form-item>
      <el-form-item label="预警库存">
        <el-input-number v-model="props.form.minStock" :min="0" style="width:100%" />
      </el-form-item>
      <el-form-item label="仓库ID">
        <el-input-number v-model="props.form.warehouseId" :min="1" style="width:100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="emit('save')">保存</el-button>
    </template>
  </el-dialog>
</template>
