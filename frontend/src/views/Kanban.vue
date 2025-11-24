<script setup>
import { onMounted, computed } from 'vue'
import { RouterLink } from 'vue-router'
import { useTicketStore } from '@/stores/tickets'
import { Bug, Sparkles, Clock, AlertTriangle } from 'lucide-vue-next'

const ticketStore = useTicketStore()

onMounted(() => {
  ticketStore.fetchTickets()
})

const columns = [
  { id: 'APPROVED', title: 'Por Hacer', statuses: ['NEW', 'APPROVED'] },
  { id: 'IN_PROGRESS', title: 'En Progreso', statuses: ['IN_PROGRESS'] },
  { id: 'QA', title: 'En QA', statuses: ['QA'] },
  { id: 'QA_RETURNED', title: 'Retornados', statuses: ['QA_RETURNED'] }
]

const ticketsByColumn = computed(() => {
  const result = {}
  columns.forEach(col => {
    result[col.id] = ticketStore.tickets.filter(t => col.statuses.includes(t.status))
  })
  return result
})

function getColumnColor(id) {
  const colors = {
    'APPROVED': 'border-blue-500',
    'IN_PROGRESS': 'border-purple-500',
    'QA': 'border-primary-500',
    'QA_RETURNED': 'border-red-500'
  }
  return colors[id] || 'border-dark-600'
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('es-PE', { day: '2-digit', month: 'short' })
}
</script>

<template>
  <div>
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-white">Tablero Kanban</h1>
      <p class="text-dark-400 mt-1">Gestiona el flujo de trabajo de tus tickets</p>
    </div>

    <div v-if="ticketStore.loading" class="card py-12 text-center text-dark-400">
      Cargando tickets...
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
      <div 
        v-for="column in columns" 
        :key="column.id"
        class="bg-dark-800/50 rounded-xl p-4"
      >
        <!-- Column Header -->
        <div :class="['border-l-4 pl-3 mb-4', getColumnColor(column.id)]">
          <h2 class="font-semibold text-white">{{ column.title }}</h2>
          <p class="text-sm text-dark-400">{{ ticketsByColumn[column.id].length }} tickets</p>
        </div>

        <!-- Tickets -->
        <div class="space-y-3">
          <RouterLink
            v-for="ticket in ticketsByColumn[column.id]"
            :key="ticket.id"
            :to="`/tickets/${ticket.id}`"
            class="block p-4 rounded-lg bg-dark-800 hover:bg-dark-700 transition-colors border border-dark-700"
          >
            <div class="flex items-start gap-3">
              <div 
                :class="[
                  'w-8 h-8 rounded-lg flex items-center justify-center flex-shrink-0',
                  ticket.type === 'BUG' ? 'bg-red-500/10' : 'bg-primary-500/10'
                ]"
              >
                <Bug v-if="ticket.type === 'BUG'" class="w-4 h-4 text-red-400" />
                <Sparkles v-else class="w-4 h-4 text-primary-400" />
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-xs text-dark-500 mb-1">#{{ ticket.id }}</p>
                <h3 class="text-sm font-medium text-white line-clamp-2">{{ ticket.title }}</h3>
                <p class="text-xs text-dark-400 mt-2">{{ ticket.projectName }}</p>
              </div>
            </div>

            <div class="flex items-center justify-between mt-3 pt-3 border-t border-dark-700">
              <div 
                v-if="ticket.slaDeadline"
                :class="['flex items-center gap-1 text-xs', ticket.overdue ? 'text-red-400' : 'text-dark-500']"
              >
                <Clock class="w-3 h-3" />
                {{ formatDate(ticket.slaDeadline) }}
              </div>
              <span 
                v-if="ticket.overdue" 
                class="flex items-center gap-1 text-xs text-red-400"
              >
                <AlertTriangle class="w-3 h-3" />
                Vencido
              </span>
            </div>
          </RouterLink>

          <div 
            v-if="ticketsByColumn[column.id].length === 0"
            class="p-4 text-center text-dark-500 text-sm"
          >
            Sin tickets
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
