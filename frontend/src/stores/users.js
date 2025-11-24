import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/services/api'

export const useUserStore = defineStore('users', () => {
  const developers = ref([])
  const loading = ref(false)
  const error = ref(null)

  async function fetchDevelopers() {
    loading.value = true
    error.value = null
    try {
      const response = await api.get('/users/developers')
      developers.value = response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al cargar desarrolladores'
    } finally {
      loading.value = false
    }
  }

  return {
    developers,
    loading,
    error,
    fetchDevelopers
  }
})
