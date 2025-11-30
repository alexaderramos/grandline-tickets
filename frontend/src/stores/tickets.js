import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/services/api'

export const useTicketStore = defineStore('tickets', () => {
  const tickets = ref([])
  const currentTicket = ref(null)
  const loading = ref(false)
  const error = ref(null)

  async function fetchTickets() {
    loading.value = true
    error.value = null
    try {
      const response = await api.get('/tickets')
      tickets.value = response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al cargar tickets'
    } finally {
      loading.value = false
    }
  }

  async function fetchTicketById(id) {
    loading.value = true
    error.value = null
    try {
      const response = await api.get(`/tickets/${id}`)
      currentTicket.value = response.data
      return response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al cargar ticket'
      return null
    } finally {
      loading.value = false
    }
  }

  async function createTicket(ticketData) {
    loading.value = true
    error.value = null
    try {
      const response = await api.post('/tickets', ticketData)
      tickets.value.unshift(response.data)
      return response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al crear ticket'
      return null
    } finally {
      loading.value = false
    }
  }

  async function updateStatus(ticketId, newStatus, comment = '') {
    loading.value = true
    error.value = null
    try {
      const response = await api.put(`/tickets/${ticketId}/status`, { 
        newStatus, 
        comment 
      })
      const index = tickets.value.findIndex(t => t.id === ticketId)
      if (index !== -1) {
        tickets.value[index] = response.data
      }
      if (currentTicket.value?.id === ticketId) {
        currentTicket.value = response.data
      }
      return response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al actualizar estado'
      return null
    } finally {
      loading.value = false
    }
  }

  async function assignTicket(ticketId, assigneeId) {
    loading.value = true
    error.value = null
    try {
      const response = await api.put(`/tickets/${ticketId}/assign`, { assigneeId })
      const index = tickets.value.findIndex(t => t.id === ticketId)
      if (index !== -1) {
        tickets.value[index] = response.data
      }
      if (currentTicket.value?.id === ticketId) {
        currentTicket.value = response.data
      }
      return response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al asignar ticket'
      return null
    } finally {
      loading.value = false
    }
  }

  async function addQuote(ticketId, quotedHours, quotedCost) {
    loading.value = true
    error.value = null
    try {
      const response = await api.post(`/tickets/${ticketId}/quote`, { 
        quotedHours, 
        quotedCost 
      })
      const index = tickets.value.findIndex(t => t.id === ticketId)
      if (index !== -1) {
        tickets.value[index] = response.data
      }
      if (currentTicket.value?.id === ticketId) {
        currentTicket.value = response.data
      }
      return response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al cotizar'
      return null
    } finally {
      loading.value = false
    }
  }

  async function approveQuote(ticketId) {
    loading.value = true
    error.value = null
    try {
      const response = await api.post(`/tickets/${ticketId}/approve`)
      const index = tickets.value.findIndex(t => t.id === ticketId)
      if (index !== -1) {
        tickets.value[index] = response.data
      }
      if (currentTicket.value?.id === ticketId) {
        currentTicket.value = response.data
      }
      return response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al aprobar'
      return null
    } finally {
      loading.value = false
    }
  }

  async function rejectQuote(ticketId, reason) {
    loading.value = true
    error.value = null
    try {
      const response = await api.post(`/tickets/${ticketId}/reject`, reason)
      const index = tickets.value.findIndex(t => t.id === ticketId)
      if (index !== -1) {
        tickets.value[index] = response.data
      }
      if (currentTicket.value?.id === ticketId) {
        currentTicket.value = response.data
      }
      return response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Error al rechazar'
      return null
    } finally {
      loading.value = false
    }
  }

  return {
    tickets,
    currentTicket,
    loading,
    error,
    fetchTickets,
    fetchTicketById,
    createTicket,
    updateStatus,
    assignTicket,
    addQuote,
    approveQuote,
    rejectQuote
  }
})
