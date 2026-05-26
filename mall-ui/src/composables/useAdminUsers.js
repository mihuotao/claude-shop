import { ref, reactive, shallowRef } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminUsers, createAdminUser, updateAdminUser, deleteAdminUser, updateUserStatus } from '@/api/admin'

export function useAdminUsers() {
  const keyword = shallowRef('')
  const list = ref([])
  const total = shallowRef(0)
  const pageNum = shallowRef(1)
  const pageSize = shallowRef(10)
  const loading = shallowRef(false)

  const dialogVisible = shallowRef(false)
  const isEdit = shallowRef(false)
  const form = reactive({
    id: null,
    username: '',
    password: '',
    nickname: '',
    phone: '',
    email: '',
    status: 1,
  })

  const resetForm = () => {
    Object.assign(form, {
      id: null,
      username: '',
      password: '',
      nickname: '',
      phone: '',
      email: '',
      status: 1,
    })
  }

  const fetchData = async () => {
    loading.value = true
    try {
      const res = await getAdminUsers({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: keyword.value,
      })
      list.value = res.data?.records || []
      total.value = res.data?.total || 0
    } finally {
      loading.value = false
    }
  }

  const openCreate = () => {
    isEdit.value = false
    resetForm()
    dialogVisible.value = true
  }

  const openEdit = (row) => {
    isEdit.value = true
    Object.assign(form, {
      id: row.id,
      username: row.username,
      password: '',
      nickname: row.nickname || '',
      phone: row.phone || '',
      email: row.email || '',
      status: row.status ?? 1,
    })
    dialogVisible.value = true
  }

  const save = async () => {
    if (!form.username) {
      ElMessage.warning('请输入用户名')
      return
    }
    if (!isEdit.value && !form.password) {
      ElMessage.warning('请输入密码')
      return
    }

    if (isEdit.value) {
      const payload = {
        nickname: form.nickname,
        phone: form.phone,
        email: form.email,
        status: form.status,
      }
      if (form.password) payload.password = form.password
      await updateAdminUser(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createAdminUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        phone: form.phone,
        email: form.email,
        status: form.status,
      })
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    await fetchData()
  }

  const remove = async (row) => {
    try {
      await ElMessageBox.confirm(`确定删除用户 ${row.username}？`, '提示', { type: 'warning' })
    } catch {
      return
    }
    await deleteAdminUser(row.id)
    ElMessage.success('删除成功')
    await fetchData()
  }

  const toggleStatus = async (row) => {
    const newStatus = row.status === 1 ? 0 : 1
    await updateUserStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
  }

  return {
    keyword,
    list,
    total,
    pageNum,
    pageSize,
    loading,
    dialogVisible,
    isEdit,
    form,
    fetchData,
    openCreate,
    openEdit,
    save,
    remove,
    toggleStatus,
  }
}
