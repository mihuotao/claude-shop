import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCartStore = defineStore('cart', () => {
  const items = ref(JSON.parse(localStorage.getItem('cart') || '[]'))

  const totalCount = computed(() => items.value.reduce((s, i) => s + i.quantity, 0))
  const totalAmount = computed(() => items.value.reduce((s, i) => s + i.price * i.quantity, 0))
  const checkedItems = computed(() => items.value.filter(i => i.checked))
  const checkedAmount = computed(() => checkedItems.value.reduce((s, i) => s + i.price * i.quantity, 0))

  function addItem(product) {
    const exist = items.value.find(i => i.skuId === product.skuId)
    if (exist) {
      exist.quantity += product.quantity || 1
    } else {
      items.value.push({ ...product, checked: true, quantity: product.quantity || 1 })
    }
    saveCart()
  }

  function removeItem(skuId) {
    items.value = items.value.filter(i => i.skuId !== skuId)
    saveCart()
  }

  function updateQuantity(skuId, quantity) {
    const item = items.value.find(i => i.skuId === skuId)
    if (item) item.quantity = Math.max(1, quantity)
    saveCart()
  }

  function toggleCheck(skuId) {
    const item = items.value.find(i => i.skuId === skuId)
    if (item) item.checked = !item.checked
    saveCart()
  }

  function toggleAll(checked) {
    items.value.forEach(i => i.checked = checked)
    saveCart()
  }

  function clearChecked() {
    items.value = items.value.filter(i => !i.checked)
    saveCart()
  }

  function saveCart() {
    localStorage.setItem('cart', JSON.stringify(items.value))
  }

  return { items, totalCount, totalAmount, checkedItems, checkedAmount,
    addItem, removeItem, updateQuantity, toggleCheck, toggleAll, clearChecked }
}, {
  persist: true,
})
