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
  <el-dialog :model-value="props.modelValue" :title="props.isEdit ? '编辑用户' : '新增用户'" width="520px" @close="closeDialog">
    <el-form :model="props.form" label-width="100px">
      <el-form-item label="用户名">
        <el-input v-model="props.form.username" :disabled="props.isEdit" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="props.form.password" type="password" placeholder="不修改可留空" />
      </el-form-item>
      <el-form-item label="昵称">
        <el-input v-model="props.form.nickname" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="props.form.phone" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="props.form.email" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="props.form.status" style="width:100%">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="emit('save')">保存</el-button>
    </template>
  </el-dialog>
</template>
