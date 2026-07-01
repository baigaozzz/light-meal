import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCartStore = defineStore('cart', () => {
  const items = ref(JSON.parse(localStorage.getItem('cart') || '[]'))

  const totalCount = computed(() => items.value.reduce((s, i) => s + i.quantity, 0))
  const totalPrice = computed(() => items.value.reduce((s, i) => s + i.price * i.quantity, 0))

  function save() { localStorage.setItem('cart', JSON.stringify(items.value)) }

  function addItem(product) {
    const exist = items.value.find(i => i.productId === product.id)
    if (exist) { exist.quantity++ }
    else {
      items.value.push({
        productId: product.id, productName: product.name,
        image: product.image, price: product.price, quantity: 1
      })
    }
    save()
  }

  function removeItem(productId) {
    const idx = items.value.findIndex(i => i.productId === productId)
    if (idx > -1) {
      items.value[idx].quantity--
      if (items.value[idx].quantity <= 0) items.value.splice(idx, 1)
    }
    save()
  }

  function clearCart() { items.value = []; save() }

  return { items, totalCount, totalPrice, addItem, removeItem, clearCart }
})
