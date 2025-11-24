<script setup>
import { onMounted, ref, computed } from 'vue'
import { RouterLink } from 'vue-router'
import { useTicketStore } from '@/stores/tickets'
import { useAuthStore } from '@/stores/auth'
import { 
  Search, 
  Filter, 
  Bug, 
  Sparkles,
  Clock,
  AlertTriangle,
  Plus
} from 'lucide-vue-next'

const ticketStore = useTicketStore()
const authStore = useAuthStore()

const searchQuery = ref('')
const filterStatus = ref('')
const filterType = ref('')

onMounted(() => {
  ticketStore.fetchTickets()
})

const filteredTickets = computed(() => {
  let tickets = [...ticketStore.tickets]

  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    tickets = tickets.filter(t => 
      t.title.toLowerCase().includes(query) ||
      t.id.toString().includes(query) ||
      t.projectName.toLowerCase().includes(query)
    )
  }

  if (filterStatus.value) {
    tickets = tickets.filter(t => t.status === filterStatus.value)
  }

  if (filterType.value) {
    tickets = tickets.filter(t => t.type === filterType.value)
  }

  return tickets.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
})

function getStatusBadge(status) {
  const statuses = {
    NEW: { label: 'Nuevo', class: 'badge-new' },
    PENDING_INFO: { label: 'Pendiente Info', class: 'badge-pending' },
    PENDING_APPROVAL: { label: 'Por Aprobar', class: 'badge-pending' },
    APPROVED: { label: 'Aprobado', class: 'badge-resolved' },
    REJECTED: { label: 'Rechazado', class: 'badge-returned' },
    IN_PROGRESS: { label: 'En Progreso', class: 'badge-progress' },
    QA: { label: 'En QA', class: 'badge-qa' },
    QA_RETURNED: { label: 'Retornado', class: 'badge-returned' },
    RESOLVED: { label: 'Resuelto', class: 'badge-resolved' },
    CLOSED: { label: 'Cerrado', class: 'badge-closed' }
  }
  return statuses[status] || { label: status, class: 'badge-closed' }
}

function getPriorityBadge(priority) {
  const priorities = {
    CRITICAL: { label: 'Crítico', class: 'badge-critical' },
    HIGH: { label: 'Alto', class: 'badge-high' },
    NORMAL: { label: 'Normal', class: 'badge-normal' },
    LOW: { label: 'Bajo', class: 'badge-low' }
  }
  return priorities[priority] || { label: priority, class: 'badge-low' }
}

function formatDate(dateStr) {
  return new Date(dateStr).toLocaleDateString('es-PE', {
    day: '2-digit',
    month: 'short',
    year: 'numeric'
  })
}
</script>

<template>
  <div>
    <!-- Header -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-6">
      <div>
        <h1 class="text-2xl font-bold text-white">Tickets</h1>
        <p class="text-dark-400 mt-1">
          {{ filteredTickets.length }} ticket(s) encontrado(s)
        </p>
      </div>
      <RouterLink
        v-if="authStore.isClient"
        to="/tickets/new"
        class="btn-primary flex items-center gap-2"
      >
        <Plus class="w-5 h-5" />
        Nuevo Ticket
      </RouterLink>
    </div>

    <!-- Filters -->
    <div class="card mb-6">
      <div class="flex flex-col md:flex-row gap-4">
        <!-- Search -->
        <div class="relative flex-1">
          <Search class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-dark-400" />
          <input
            v-model="searchQuery"
            type="text"
            class="input pl-12"
            placeholder="Buscar por título, ID o proyecto..."
          />
        </div>

        <!-- Status Filter -->
        <div class="relative">
          <Filter class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-dark-400" />
          <select v-model="filterStatus" class="input pl-12 pr-10 appearance-none min-w-[180px]">
            <option value="">Todos los estados</option>
            <option value="NEW">Nuevo</option>
            <option value="PENDING_APPROVAL">Por Aprobar</option>
            <option value="IN_PROGRESS">En Progreso</option>
            <option value="QA">En QA</option>
            <option value="QA_RETURNED">Retornado</option>
            <option value="RESOLVED">Resuelto</option>
            <option value="CLOSED">Cerrado</option>
          </select>
        </div>

        <!-- Type Filter -->
        <select v-model="filterType" class="input appearance-none min-w-[150px]">
          <option value="">Todos los tipos</option>
          <option value="BUG">Bugs</option>
          <option value="FEATURE">Features</option>
        </select>
      </div>
    </div>

    <!-- Tickets List -->
    <div v-if="ticketStore.loading" class="card py-12 text-center text-dark-400">
      Cargando tickets...
    </div>

    <div v-else-if="filteredTickets.length === 0" class="card py-12 text-center">
      <p class="text-dark-400">No se encontraron tickets</p>
    </div>

    <div v-else class="space-y-3">
      <RouterLink
        v-for="ticket in filteredTickets"
        :key="ticket.id"
        :to="`/tickets/${ticket.id}`"
        class="card block hover:border-dark-600 transition-colors"
      >
        <div class="flex items-start gap-4">
          <!-- Type Icon -->
          <div 
            :class="[
              'w-12 h-12 rounded-xl flex items-center justify-center flex-shrink-0',
              ticket.type === 'BUG' ? 'bg-red-500/10' : 'bg-primary-500/10'
            ]"
          >
            <Bug v-if="ticket.type === 'BUG'" class="w-6 h-6 text-red-400" />
            <Sparkles v-else class="w-6 h-6 text-primary-400" />
          </div>

          <!-- Content -->
          <div class="flex-1 min-w-0">
            <div class="flex flex-wrap items-center gap-2 mb-2">
              <span class="text-sm text-dark-500">#{{ ticket.id }}</span>
              <span :class="['badge', getStatusBadge(ticket.status).class]">
                {{ getStatusBadge(ticket.status).label }}
              </span>
              <span :class="['badge', getPriorityBadge(ticket.priority).class]">
                {{ getPriorityBadge(ticket.priority).label }}
              </span>
              <span v-if="ticket.overdue" class="badge badge-returned flex items-center gap-1">
                <AlertTriangle class="w-3 h-3" />
                Vencido
              </span>
            </div>

            <h3 class="text-lg font-medium text-white mb-1">{{ ticket.title }}</h3>
            
            <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-dark-400">
              <span>{{ ticket.projectName }}</span>
              <span>{{ ticket.reporterName }}</span>
              <span v-if="ticket.assigneeName" class="text-primary-400">
                Asignado: {{ ticket.assigneeName }}
              </span>
            </div>
          </div>

          <!-- Date & SLA -->
          <div class="hidden sm:block text-right flex-shrink-0">
            <p class="text-sm text-dark-400">{{ formatDate(ticket.createdAt) }}</p>
            <div 
              v-if="ticket.slaDeadline" 
              :class="[
                'flex items-center gap-1 text-sm mt-1',
                ticket.overdue ? 'text-red-400' : 'text-dark-500'
              ]"
            >
              <Clock class="w-4 h-4" />
              {{ formatDate(ticket.slaDeadline) }}
            </div>
          </div>
        </div>
      </RouterLink>
    </div>
  </div>
</template>
