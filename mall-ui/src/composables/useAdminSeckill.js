import { ref, reactive, shallowRef } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSeckillActivities, createSeckillActivity, updateSeckillActivity, deleteSeckillActivity } from '@/api/admin'

export function useAdminSeckill() {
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
    name: '',
    spuId: null,
    skuId: null,
    seckillPrice: 0,
    stock: 100,
    limitPerUser: 1,
    startTime: null,
    endTime: null,
  })

  const resetForm = () => {
    Object.assign(form, {
      id: null,
      name: '',
      spuId: null,
      skuId: null,
      seckillPrice: 0,
      stock: 100,
      limitPerUser: 1,
      startTime: null,
      endTime: null,
    })
  }

  const fetchData = async () => {
    loading.value = true
    try {
      const res = await getSeckillActivities({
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
      name: row.name,
      spuId: row.spuId,
      skuId: row.skuId,
      seckillPrice: row.seckillPrice,
      stock: row.stock,
      limitPerUser: row.limitPerUser,
      startTime: row.startTime,
      endTime: row.endTime,
    })
    dialogVisible.value = true
  }

  const save = async () => {
    if (!form.name) {
      ElMessage.warning('请输入活动名称')
      return
    }
    if (!form.skuId) {
      ElMessage.warning('请输入 SKU ID')
      return
    }
    if (!form.startTime || !form.endTime) {
      ElMessage.warning('请选择活动时间')
      return
    }

    const payload = {
      name: form.name,
      spuId: form.spuId,
      skuId: form.skuId,
      seckillPrice: form.seckillPrice,
      stock: form.stock,
      limitPerUser: form.limitPerUser,
      startTime: form.startTime,
      endTime: form.endTime,
    }

    if (isEdit.value) {
      await updateSeckillActivity(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createSeckillActivity(payload)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    await fetchData()
  }

  const remove = async (row) => {
    try {
      await ElMessageBox.confirm('确定删除该秒杀活动？', '提示', { type: 'warning' })
    } catch {
      return
    }
    await deleteSeckillActivity(row.id)
    ElMessage.success('删除成功')
    await fetchData()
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
  }
}
