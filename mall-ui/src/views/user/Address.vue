<template>
  <div class="container" style="padding:30px 0">
    <div class="flex-between" style="margin-bottom:24px">
      <h2>收货地址</h2>
      <el-button type="primary" @click="openDialog()">新增地址</el-button>
    </div>
    <div v-if="addresses.length" class="address-grid">
      <div v-for="addr in addresses" :key="addr.id" class="address-card card" :class="{ active: addr.isDefault }">
        <div class="flex-between" style="margin-bottom:12px">
          <div>
            <b style="font-size:16px">{{ addr.contactName }}</b>
            <span style="margin-left:12px;color:var(--text-secondary)">{{ addr.contactPhone }}</span>
          </div>
          <el-tag v-if="addr.isDefault" type="danger" size="small">默认</el-tag>
        </div>
        <div style="color:var(--text-secondary);font-size:14px;line-height:1.6;margin-bottom:12px">
          {{ addr.province }}{{ addr.city }}{{ addr.district }} {{ addr.detail }}
        </div>
        <div class="flex" style="gap:12px">
          <el-button link type="primary" @click="openDialog(addr)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(addr.id)">删除</el-button>
          <el-button v-if="!addr.isDefault" link @click="handleSetDefault(addr.id)">设为默认</el-button>
        </div>
      </div>
    </div>
    <div v-else class="card flex-center" style="padding:80px 0;color:var(--text-secondary)">暂无收货地址</div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑地址' : '新增地址'" width="520px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="收货人"><el-input v-model="form.contactName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.contactPhone" /></el-form-item>
        <el-form-item label="所在地区">
          <el-cascader v-model="form.region" :options="regionOptions" placeholder="请选择省市区" style="width:100%" />
        </el-form-item>
        <el-form-item label="详细地址"><el-input v-model="form.detail" type="textarea" /></el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="form.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddressList, saveAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/user'

const addresses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ id: null, contactName: '', contactPhone: '', region: [], detail: '', isDefault: false })
const regionOptions = [
  { value: '广东省', label: '广东省', children: [
    { value: '深圳市', label: '深圳市', children: [{ value: '南山区', label: '南山区' }, { value: '福田区', label: '福田区' }, { value: '宝安区', label: '宝安区' }] },
    { value: '广州市', label: '广州市', children: [{ value: '天河区', label: '天河区' }, { value: '海珠区', label: '海珠区' }] },
  ]},
  { value: '北京市', label: '北京市', children: [
    { value: '北京市', label: '北京市', children: [{ value: '朝阳区', label: '朝阳区' }, { value: '海淀区', label: '海淀区' }] },
  ]},
]

async function fetchAddresses() {
  try {
    const res = await getAddressList()
    addresses.value = res.data || []
  } catch { addresses.value = [] }
}

function openDialog(addr) {
  if (addr) {
    isEdit.value = true
    Object.assign(form, { ...addr, region: [addr.province, addr.city, addr.district] })
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, contactName: '', contactPhone: '', region: [], detail: '', isDefault: false })
  }
  dialogVisible.value = true
}

async function handleSave() {
  const [province, city, district] = form.region
  const data = { ...form, province, city, district }
  try {
    if (isEdit.value) {
      await updateAddress(form.id, data)
      ElMessage.success('修改成功')
    } else {
      await saveAddress(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchAddresses()
  } catch {}
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除该地址？', '提示', { type: 'warning' })
  try {
    await deleteAddress(id)
    ElMessage.success('删除成功')
    fetchAddresses()
  } catch {}
}

async function handleSetDefault(id) {
  try {
    await setDefaultAddress(id)
    ElMessage.success('设置成功')
    fetchAddresses()
  } catch {}
}

onMounted(fetchAddresses)
</script>

<style scoped lang="scss">
.address-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.address-card { padding: 20px; position: relative; cursor: pointer; transition: all .2s; }
.address-card.active { border-color: var(--primary); }
</style>
