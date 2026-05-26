<template>
  <div class="flex-center" style="min-height:100vh;background:linear-gradient(135deg,#667eea,#764ba2)">
    <div class="card" style="width:420px;padding:40px">
      <h2 style="text-align:center;margin-bottom:32px;font-size:24px">注册账号</h2>
      <el-form :model="form" :rules="rules" ref="formRef" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名（4-32位）" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码（6-32位）" show-password />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item>
          <el-button type="danger" style="width:100%" @click="handleRegister" :loading="loading">注册</el-button>
        </el-form-item>
      </el-form>
      <div style="text-align:center">已有账号？<router-link to="/login" style="color:var(--primary)">立即登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const auth = useAuthStore()
const loading = ref(false)
const formRef = ref(null)
const form = reactive({ username: '', password: '', phone: '' })
const rules = {
  username: [{ required: true, min: 4, max: 32, message: '用户名4-32位', trigger: 'blur' }],
  password: [{ required: true, min: 6, max: 32, message: '密码6-32位', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
}

async function handleRegister() {
  await formRef.value.validate()
  loading.value = true
  try {
    await auth.register({ ...form })
    ElMessage.success('注册成功，请登录')
  } catch (e) {
    ElMessage.error(e.message || '注册失败')
  } finally { loading.value = false }
}
</script>
