import { ref, reactive, shallowRef } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStockList, createStock, updateStock, adjustStock, deleteStock } from '@/api/admin'

export function useAdminInventory() {
  const keyword = shallowRef('')
  const list = ref([])
  const total = shallowRef(0)
  const pageNum = shallowRef(1)
  const pageSize = shallowRef(10)
  const loading = shallowRef(false)

  const dialogVisible = shallowRef(false)
  const adjustVisible = shallowRef(false)
  const isEdit = shallowRef(false)

  const form = reactive({
    id: null,
    skuId: null,
    totalStock: 0,
    minStock: 10,
    warehouseId: 1,
  })

  const adjustForm = reactive({
    id: null,
    skuCode: '',
    availableStock: 0,
    delta: 0,
  })

  const resetForm = () => {
    Object.assign(form, {
      id: null,
      skuId: null,
      totalStock: 0,
      minStock: 10,
      warehouseId: 1,
    })
  }

  const fetchData = async () => {
    loading.value = true
    try {
      const res = await getStockList({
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
      skuId: row.skuId,
      totalStock: row.totalStock,
      minStock: row.minStock,
      warehouseId: row.warehouseId || 1,
    })
    dialogVisible.value = true
  }

  const save = async () => {
    if (!form.skuId) {
      ElMessage.warning('请输入 SKU ID')
      return
    }
    if (isEdit.value) {
      await updateStock(form.id, {
        totalStock: form.totalStock,
        minStock: form.minStock,
        warehouseId: form.warehouseId,
      })
      ElMessage.success('库存更新成功')
    } else {
      await createStock({
        skuId: form.skuId,
        totalStock: form.totalStock,
        minStock: form.minStock,
        warehouseId: form.warehouseId,
      })
      ElMessage.success('库存创建成功')
    }
    dialogVisible.value = false
    await fetchData()
  }

  const openAdjust = (row) => {
    Object.assign(adjustForm, {
      id: row.id,
      skuCode: row.skuCode,
      availableStock: row.availableStock,
      delta: 0,
    })
    adjustVisible.value = true
  }

  const saveAdjust = async () => {
    if (!adjustForm.delta) {
      ElMessage.warning('请输入调整数量')
      return
    }
    await adjustStock(adjustForm.id, { delta: adjustForm.delta })
    ElMessage.success('库存调整成功')
    adjustVisible.value = false
    await fetchData()
  }

  const remove = async (row) => {
    try {
      await ElMessageBox.confirm(`确定删除 SKU ${row.skuCode} 的库存记录？`, '提示', { type: 'warning' })
    } catch {
      return
    }
    await deleteStock(row.id)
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
    adjustVisible,
    isEdit,
    form,
    adjustForm,
    fetchData,
    openCreate,
    openEdit,
    save,
    openAdjust,
    saveAdjust,
    remove,
  }
}
