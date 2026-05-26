import { ref, reactive, shallowRef } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCouponTemplates, createCouponTemplate, updateCouponTemplate, deleteCouponTemplate } from '@/api/admin'

export function useAdminCoupons() {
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
    type: 1,
    faceValue: 10,
    threshold: 0,
    maxDiscount: null,
    totalQuantity: 100,
    perUserLimit: 1,
    validDays: 30,
    startTime: null,
    endTime: null,
    status: 1,
  })

  const resetForm = () => {
    Object.assign(form, {
      id: null,
      name: '',
      type: 1,
      faceValue: 10,
      threshold: 0,
      maxDiscount: null,
      totalQuantity: 100,
      perUserLimit: 1,
      validDays: 30,
      startTime: null,
      endTime: null,
      status: 1,
    })
  }

  const fetchData = async () => {
    loading.value = true
    try {
      const res = await getCouponTemplates({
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
      type: row.type,
      faceValue: row.faceValue,
      threshold: row.threshold,
      maxDiscount: row.maxDiscount,
      totalQuantity: row.totalQuantity,
      perUserLimit: row.perUserLimit,
      validDays: row.validDays,
      startTime: row.startTime || null,
      endTime: row.endTime || null,
      status: row.status,
    })
    dialogVisible.value = true
  }

  const save = async () => {
    if (!form.name) {
      ElMessage.warning('请输入优惠券名称')
      return
    }
    if (!form.faceValue) {
      ElMessage.warning('请输入优惠值')
      return
    }
    if (!form.validDays && !form.endTime) {
      ElMessage.warning('请设置有效期天数或结束时间')
      return
    }

    const payload = {
      name: form.name,
      type: form.type,
      faceValue: form.faceValue,
      threshold: form.threshold,
      maxDiscount: form.type === 2 ? form.maxDiscount : null,
      totalQuantity: form.totalQuantity,
      perUserLimit: form.perUserLimit,
      validDays: form.validDays,
      startTime: form.startTime,
      endTime: form.endTime,
      status: form.status,
    }

    if (isEdit.value) {
      await updateCouponTemplate(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createCouponTemplate(payload)
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    await fetchData()
  }

  const remove = async (row) => {
    try {
      await ElMessageBox.confirm(`确定删除优惠券 ${row.name}？`, '提示', { type: 'warning' })
    } catch {
      return
    }
    await deleteCouponTemplate(row.id)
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
